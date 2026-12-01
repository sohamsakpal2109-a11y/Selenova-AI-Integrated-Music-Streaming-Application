package echo.music.iad1tya.chat

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import echo.music.iad1tya.LocalPlayerConnection

const val CHAT_ROUTE = "selenova_chat"

@Composable
fun ChatRoute(navController: NavController) {
    val playerConnection = LocalPlayerConnection.current
    val nowPlaying: String? = if (playerConnection != null) {
        val metadata by playerConnection.mediaMetadata.collectAsState()
        metadata?.let { m ->
            val artists = m.artists.joinToString(", ") { it.name }
            if (artists.isBlank()) m.title else "${m.title} - $artists"
        }
    } else null

    // Activity-scoped, so the conversation survives leaving the chat and coming back.
    // Remove the viewModelStoreOwner argument if you want a fresh chat each time.
    val owner = LocalActivity.current as ComponentActivity

    SelenovaTheme {
        ChatScreen(
            onBack = { navController.navigateUp() },
            nowPlaying = nowPlaying,
            vm = viewModel<ChatViewModel>(viewModelStoreOwner = owner)
        )
    }
}