package echo.music.iad1tya.chat

import java.io.IOException

/** A file that has been uploaded to the Gemini Files API. */
data class UploadedFile(
    val displayName: String,
    val uri: String,
    val mimeType: String
)

/** One message in the conversation. Error bubbles are UI-only and never sent to Gemini. */
data class ChatMessage(
    val id: Long,
    val text: String,
    val fromUser: Boolean,
    val file: UploadedFile? = null,
    val isError: Boolean = false
)

/**
 * Any failure talking to Gemini, already worded for the end user.
 *
 * @param canFallback true when trying a different model may succeed (quota, overload, missing model)
 * @param authProblem true when the API key is missing or rejected
 */
class GeminiException(
    message: String,
    val code: Int = 0,
    val canFallback: Boolean = false,
    val authProblem: Boolean = false
) : IOException(message)
