package echo.music.iad1tya.chat

import android.content.Context

/** Keeps the user's Gemini API key on the device (app-private storage, excluded from backups). */
class ApiKeyStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("selenova_prefs", Context.MODE_PRIVATE)

    fun get(): String = prefs.getString(KEY, "").orEmpty().trim()

    fun set(value: String) {
        prefs.edit().putString(KEY, value.trim()).apply()
    }

    private companion object {
        const val KEY = "gemini_api_key"
    }
}
