package echo.music.iad1tya.chat

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.BufferedSink
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * Thin Gemini REST client (generateContent + Files API).
 *
 * Free-tier friendly: the default model is a Flash-Lite model (~500 free requests/day) and the
 * client automatically falls back to the next model when one is out of quota, overloaded or missing.
 */
class GeminiApi(context: Context, private val keyStore: ApiKeyStore) {

    companion object {
        /**
         * Optional: paste a key here to bake it into the app. Leave empty to use the in-app
         * "Connect Gemini" dialog instead (recommended - the key stays out of your source code).
         */
        const val EMBEDDED_API_KEY = ""

        /**
         * Tried in order. Flash-Lite models have the largest free daily allowance, so they come
         * first; the full Flash models are only used as a fallback.
         */
        private val MODELS = listOf(
            "gemini-3.5-flash-lite",
            "gemini-3.1-flash-lite",
            "gemini-3.8-flash",
            "gemini-3.5-flash"
        )

        private const val BASE = "https://generativelanguage.googleapis.com"
        private const val MAX_HISTORY_MESSAGES = 30
        private const val MAX_FILE_BYTES = 200L * 1024 * 1024
        private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()

        private const val SYSTEM_PROMPT =
            "You are Selenova, a polished, knowledgeable AI assistant inside a music app. " +
                "You are great at music, artists, lyrics, playlists and music theory, but you can " +
                "help with any topic. Answer clearly and naturally, and keep answers concise unless " +
                "the user asks for detail. Use simple Markdown (short paragraphs, lists, **bold**) " +
                "when it helps. If a file is attached, treat it as the primary source for questions " +
                "about it, and say so if the file cannot answer something. Never claim to have " +
                "searched the internet."
    }

    private val appContext = context.applicationContext

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(2, TimeUnit.MINUTES)
        .readTimeout(2, TimeUnit.MINUTES)
        .build()

    /** Index into [MODELS] that worked last time, so we don't re-hit an exhausted model first. */
    @Volatile
    private var startIndex = 0

    private fun apiKey(): String = keyStore.get().ifBlank { EMBEDDED_API_KEY }.trim()

    fun hasKey(): Boolean = apiKey().isNotBlank()

    // ---------------------------------------------------------------------------------------
    // Chat
    // ---------------------------------------------------------------------------------------

    /** [history] must end with the user's latest message. Returns the model's reply text. */
    suspend fun generate(history: List<ChatMessage>, nowPlaying: String? = null): String = withContext(Dispatchers.IO) {
        val key = requireKey()
        val body = buildPayload(history, nowPlaying).toString().toRequestBody(JSON_TYPE)

        var lastError: GeminiException? = null
        for (offset in MODELS.indices) {
            val index = (startIndex + offset) % MODELS.size
            try {
                val reply = callModel(MODELS[index], key, body)
                startIndex = index
                return@withContext reply
            } catch (e: GeminiException) {
                lastError = e
                if (!e.canFallback) throw e
            }
        }
        throw lastError ?: GeminiException("The request failed. Please try again.")
    }

    private fun callModel(model: String, key: String, body: RequestBody): String {
        val request = Request.Builder()
            .url("$BASE/v1beta/models/$model:generateContent")
            .header("x-goog-api-key", key)
            .post(body)
            .build()

        return execute(request) { response, raw ->
            if (!response.isSuccessful) throw apiError(response.code, raw)
            parseReply(raw)
        }
    }

    private fun buildPayload(history: List<ChatMessage>, nowPlaying: String?): JSONObject {
        // Gemini wants strictly alternating turns that start with "user".
        val turns = ArrayList<Pair<String, MutableList<JSONObject>>>()

        for (message in history.filter { !it.isError }.takeLast(MAX_HISTORY_MESSAGES)) {
            val role = if (message.fromUser) "user" else "model"
            val parts = ArrayList<JSONObject>()
            message.file?.let { file ->
                parts.add(
                    JSONObject().put(
                        "fileData",
                        JSONObject().put("mimeType", file.mimeType).put("fileUri", file.uri)
                    )
                )
            }
            if (message.text.isNotBlank()) {
                parts.add(JSONObject().put("text", message.text))
            }
            if (parts.isEmpty()) continue

            val last = turns.lastOrNull()
            if (last != null && last.first == role) {
                last.second.addAll(parts)
            } else {
                turns.add(role to parts)
            }
        }
        while (turns.isNotEmpty() && turns[0].first != "user") turns.removeAt(0)

        val contents = JSONArray()
        for ((role, parts) in turns) {
            contents.put(
                JSONObject()
                    .put("role", role)
                    .put("parts", JSONArray(parts))
            )
        }

        return JSONObject()
            .put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(
                        JSONObject().put(
                            "text",
                            if (nowPlaying.isNullOrBlank()) SYSTEM_PROMPT
                            else SYSTEM_PROMPT + " The user is currently listening to: $nowPlaying. " +
                                    "Mention it only when it is relevant to their question."
                        )
                    )
                )
            )
            .put("contents", contents)
            .put("generationConfig", JSONObject().put("maxOutputTokens", 8192))
    }

    private fun parseReply(raw: String): String {
        val json = try {
            JSONObject(raw)
        } catch (e: JSONException) {
            throw GeminiException("Gemini sent an unexpected response. Please try again.")
        }

        val blockReason = json.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
        if (blockReason.isNotBlank()) {
            throw GeminiException("Gemini's safety filters blocked that request. Try rephrasing it.")
        }

        val candidate = json.optJSONArray("candidates")?.optJSONObject(0)
            ?: throw GeminiException("Gemini didn't return an answer. Please try again.")

        val parts = candidate.optJSONObject("content")?.optJSONArray("parts")
        val text = buildString {
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i) ?: continue
                    if (part.optBoolean("thought", false)) continue
                    append(part.optString("text", ""))
                }
            }
        }.trim()
        if (text.isNotEmpty()) return text

        throw GeminiException(
            when (candidate.optString("finishReason")) {
                "SAFETY", "PROHIBITED_CONTENT", "BLOCKLIST", "SPII" ->
                    "That answer was blocked by Gemini's safety filters. Try rephrasing."
                "MAX_TOKENS" ->
                    "The answer was too long to generate. Try asking for something shorter."
                "RECITATION" ->
                    "Gemini declined to answer because it would repeat copyrighted text."
                else -> "Gemini returned an empty response. Please try again."
            }
        )
    }

    // ---------------------------------------------------------------------------------------
    // Files API
    // ---------------------------------------------------------------------------------------

    suspend fun uploadFile(uri: Uri): UploadedFile = withContext(Dispatchers.IO) {
        val key = requireKey()
        val displayName = queryDisplayName(uri)
        val mimeType = resolveMimeType(uri, displayName)

        val temp = File.createTempFile("selenova_upload_", ".tmp", appContext.cacheDir)
        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: throw GeminiException("Couldn't read the selected file.")
            input.use { source -> temp.outputStream().use { sink -> source.copyTo(sink) } }

            val length = temp.length()
            if (length == 0L) throw GeminiException("That file is empty.")
            if (length > MAX_FILE_BYTES) {
                throw GeminiException("That file is too large. The limit in this app is 200 MB.")
            }

            // Step 1: start a resumable upload session.
            val startBody = JSONObject()
                .put("file", JSONObject().put("display_name", displayName))
                .toString()
                .toRequestBody(JSON_TYPE)
            val startRequest = Request.Builder()
                .url("$BASE/upload/v1beta/files")
                .header("x-goog-api-key", key)
                .header("X-Goog-Upload-Protocol", "resumable")
                .header("X-Goog-Upload-Command", "start")
                .header("X-Goog-Upload-Header-Content-Length", length.toString())
                .header("X-Goog-Upload-Header-Content-Type", mimeType)
                .post(startBody)
                .build()
            val uploadUrl = execute(startRequest) { response, raw ->
                if (!response.isSuccessful) throw apiError(response.code, raw)
                response.header("X-Goog-Upload-URL")
                    ?: throw GeminiException("Gemini didn't return an upload address.")
            }

            // Step 2: send the bytes and finalize.
            val uploadRequest = Request.Builder()
                .url(uploadUrl)
                .header("X-Goog-Upload-Offset", "0")
                .header("X-Goog-Upload-Command", "upload, finalize")
                .post(FileRequestBody(temp, mimeType))
                .build()
            val fileJson = execute(uploadRequest) { response, raw ->
                if (!response.isSuccessful) throw apiError(response.code, raw)
                val root = try {
                    JSONObject(raw)
                } catch (e: JSONException) {
                    throw GeminiException("Gemini sent an unexpected upload response.")
                }
                root.optJSONObject("file") ?: root
            }

            val fileUri = fileJson.optString("uri")
            if (fileUri.isBlank()) throw GeminiException("Upload finished without a file address.")
            val resolvedMime = fileJson.optString("mimeType").ifBlank { mimeType }

            // Videos, audio and some documents are "PROCESSING" for a while before they can be used.
            if (fileJson.optString("state") == "PROCESSING") {
                waitUntilActive(key, fileJson.optString("name"))
            }

            UploadedFile(displayName = displayName, uri = fileUri, mimeType = resolvedMime)
        } finally {
            temp.delete()
        }
    }

    private suspend fun waitUntilActive(key: String, fileName: String) {
        if (fileName.isBlank()) return
        repeat(60) {
            val request = Request.Builder()
                .url("$BASE/v1beta/$fileName")
                .header("x-goog-api-key", key)
                .get()
                .build()
            val state = execute(request) { response, raw ->
                if (!response.isSuccessful) throw apiError(response.code, raw)
                runCatching { JSONObject(raw).optString("state") }.getOrDefault("")
            }
            when (state) {
                "ACTIVE", "" -> return
                "FAILED" -> throw GeminiException("Gemini couldn't process that file. The format may not be supported.")
            }
            delay(2000)
        }
        throw GeminiException("Gemini is still processing that file. Please try again in a moment.")
    }

    private fun queryDisplayName(uri: Uri): String {
        val fromProvider = runCatching {
            appContext.contentResolver.query(
                uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        return fromProvider?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "uploaded-file"
    }

    private fun resolveMimeType(uri: Uri, name: String): String {
        val fromProvider = appContext.contentResolver.getType(uri)
        if (!fromProvider.isNullOrBlank() && fromProvider != "application/octet-stream") {
            return fromProvider
        }
        val ext = name.substringAfterLast('.', "").lowercase()
        if (ext.isNotEmpty()) {
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)?.let { return it }
            val plainText = setOf(
                "txt", "lrc", "srt", "log", "ini", "yaml", "yml", "kt", "java", "py", "js",
                "ts", "c", "cpp", "h", "go", "rs", "sql", "swift"
            )
            when {
                ext in plainText -> return "text/plain"
                ext == "md" -> return "text/markdown"
                ext == "csv" -> return "text/csv"
                ext == "json" -> return "application/json"
            }
        }
        return fromProvider ?: "application/octet-stream"
    }

    // ---------------------------------------------------------------------------------------
    // Shared helpers
    // ---------------------------------------------------------------------------------------

    private fun requireKey(): String {
        val key = apiKey()
        if (key.isBlank()) {
            throw GeminiException(
                "Add your free Gemini API key to get started.",
                code = 401,
                authProblem = true
            )
        }
        return key
    }

    /** Runs [request], hands the response + body text to [handle], and maps IO failures to friendly errors. */
    private fun <T> execute(request: Request, handle: (Response, String) -> T): T {
        val result: T = try {
            client.newCall(request).execute().use { response ->
                handle(response, response.body?.string().orEmpty())
            }
        } catch (e: GeminiException) {
            throw e
        } catch (e: IOException) {
            throw GeminiException(networkMessage(e))
        }
        return result
    }

    private fun networkMessage(e: IOException): String = when (e) {
        is UnknownHostException, is ConnectException ->
            "No internet connection. Check your network and try again."
        is SocketTimeoutException -> "The request timed out. Please try again."
        else -> "Network error: ${e.message ?: "unknown problem"}."
    }

    private fun apiError(code: Int, raw: String): GeminiException {
        val error = runCatching { JSONObject(raw).optJSONObject("error") }.getOrNull()
        val status = error?.optString("status").orEmpty()
        val detail = error?.optString("message").orEmpty()

        return when {
            code == 429 || status == "RESOURCE_EXHAUSTED" -> GeminiException(
                "You've hit Gemini's free-tier limit for now. Wait a minute and retry - " +
                    "daily limits reset at midnight Pacific time.",
                code, canFallback = true
            )
            code == 404 -> GeminiException(
                "That Gemini model isn't available to your key.", code, canFallback = true
            )
            code >= 500 -> GeminiException(
                "Gemini is temporarily overloaded. Please retry in a moment.", code, canFallback = true
            )
            code == 400 && (detail.contains("API key", ignoreCase = true) || status == "API_KEY_INVALID") ->
                GeminiException(
                    "Your API key isn't valid. Open settings and paste a fresh key.",
                    code, authProblem = true
                )
            code == 401 || code == 403 -> GeminiException(
                "Gemini rejected your API key or your region/project doesn't have access." +
                    if (detail.isNotBlank()) " ($detail)" else "",
                code, authProblem = true
            )
            else -> GeminiException(
                detail.ifBlank { "The request failed (HTTP $code)." }, code
            )
        }
    }
}

private class FileRequestBody(
    private val file: File,
    private val mimeType: String
) : RequestBody() {

    override fun contentType() = mimeType.toMediaTypeOrNull()

    override fun contentLength() = file.length()

    override fun writeTo(sink: BufferedSink) {
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                sink.write(buffer, 0, read)
            }
        }
    }
}
