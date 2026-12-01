package echo.music.iad1tya.chat

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Holds the whole conversation so it survives rotation and in-flight requests aren't lost. */
class ChatViewModel(app: Application) : AndroidViewModel(app) {

    private val keyStore = ApiKeyStore(app)
    private val api = GeminiApi(app, keyStore)
    private var nextId = 1L

    val messages = mutableStateListOf<ChatMessage>()

    var nowPlaying: String? = null

    var isBusy by mutableStateOf(false)
        private set

    var isUploading by mutableStateOf(false)
        private set

    var attachment by mutableStateOf<UploadedFile?>(null)
        private set

    var showKeyDialog by mutableStateOf(!api.hasKey())
        private set

    /** Short, self-dismissing message shown above the composer. */
    var notice by mutableStateOf<String?>(null)
        private set

    /** Returns true if the message was accepted (so the UI can clear its text field). */
    fun send(text: String): Boolean {
        if (isBusy || isUploading) return false
        val prompt = text.trim()
        val file = attachment
        if (prompt.isEmpty() && file == null) return false
        if (!api.hasKey()) {
            showKeyDialog = true
            return false
        }

        messages.add(
            ChatMessage(
                id = nextId++,
                text = prompt.ifEmpty { "Please summarize this file." },
                fromUser = true,
                file = file
            )
        )
        attachment = null
        requestReply()
        return true
    }

    fun retry() {
        if (isBusy) return
        if (messages.lastOrNull()?.isError == true) messages.removeAt(messages.lastIndex)
        if (messages.lastOrNull()?.fromUser == true) requestReply()
    }

    private fun requestReply() {
        isBusy = true
        viewModelScope.launch {
            try {
                val reply = api.generate(messages.toList(), nowPlaying)
                messages.add(ChatMessage(id = nextId++, text = reply, fromUser = false))
            } catch (e: CancellationException) {
                throw e
            } catch (e: GeminiException) {
                addError(e.message ?: "The request failed. Please try again.")
                if (e.authProblem) showKeyDialog = true
            } catch (e: Exception) {
                addError("Something went wrong: ${e.message ?: e.javaClass.simpleName}")
            } finally {
                isBusy = false
            }
        }
    }

    private fun addError(text: String) {
        messages.add(ChatMessage(id = nextId++, text = text, fromUser = false, isError = true))
    }

    fun attach(uri: Uri) {
        if (isBusy || isUploading) return
        if (!api.hasKey()) {
            showKeyDialog = true
            return
        }
        isUploading = true
        viewModelScope.launch {
            try {
                attachment = api.uploadFile(uri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: GeminiException) {
                notice = e.message ?: "Couldn't upload that file."
                if (e.authProblem) showKeyDialog = true
            } catch (e: Exception) {
                notice = "Couldn't upload that file: ${e.message ?: e.javaClass.simpleName}"
            } finally {
                isUploading = false
            }
        }
    }

    fun removeAttachment() {
        attachment = null
    }

    fun newChat() {
        if (isBusy || isUploading) return
        messages.clear()
        attachment = null
    }

    fun openKeyDialog() {
        showKeyDialog = true
    }

    fun dismissKeyDialog() {
        showKeyDialog = false
    }

    /** Returns an error message to show in the dialog, or null when the key was saved. */
    fun saveKey(raw: String): String? {
        val key = raw.trim()
        if (key.length < 20 || key.any { it.isWhitespace() }) {
            return "That doesn't look like a valid API key."
        }
        keyStore.set(key)
        showKeyDialog = false
        showNotice("API key saved.")
        return null
    }

    fun showNotice(message: String) {
        notice = message
    }

    fun clearNotice() {
        notice = null
    }
}
