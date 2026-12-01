package echo.music.iad1tya.chat

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import java.util.Locale

private const val API_KEY_URL = "https://aistudio.google.com/api-keys"

private val SUGGESTIONS = listOf(
    "Recommend songs for a late-night drive",
    "Explain the story behind a famous album",
    "Build me a 30-minute focus playlist",
    "Help me write lyrics about a fresh start"
)

// ------------------------------------------------------------------------------------------
// Screen
// ------------------------------------------------------------------------------------------

@Composable
fun ChatScreen(
    onBack: () -> Unit,
    nowPlaying: String? = null,
    vm: ChatViewModel = viewModel()
) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val listState = rememberLazyListState()
    var input by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(nowPlaying) { vm.nowPlaying = nowPlaying }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) vm.attach(uri)
    }

    val speech = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (spoken.isNotBlank()) {
                input = if (input.isBlank()) spoken else input.trimEnd() + " " + spoken
            }
        }
    }

    val startVoice: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Selenova")
        }
        try {
            speech.launch(intent)
        } catch (e: ActivityNotFoundException) {
            vm.showNotice("Voice input isn't available on this device.")
        }
    }

    val copyToClipboard: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Selenova", text))
        vm.showNotice("Copied to clipboard")
    }

    val notice = vm.notice
    LaunchedEffect(notice) {
        if (notice != null) {
            delay(3500)
            vm.clearNotice()
        }
    }

    val itemCount = vm.messages.size + if (vm.isBusy) 1 else 0
    LaunchedEffect(itemCount) {
        if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
    }

    val canSend = (input.isNotBlank() || vm.attachment != null) && !vm.isBusy && !vm.isUploading

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 760.dp)
                .fillMaxWidth()
        ) {
            Header(
                onBack = onBack,
                canReset = vm.messages.isNotEmpty() && !vm.isBusy && !vm.isUploading,
                onNewChat = { vm.newChat() },
                onSettings = { vm.openKeyDialog() }
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (vm.messages.isEmpty()) {
                    EmptyState(onPick = { vm.send(it) })
                } else {
                    val lastId = vm.messages.lastOrNull()?.id
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        items(vm.messages, key = { it.id }) { message ->
                            MessageItem(
                                message = message,
                                showRetry = message.isError && message.id == lastId && !vm.isBusy,
                                onCopy = copyToClipboard,
                                onRetry = { vm.retry() }
                            )
                        }
                        if (vm.isBusy) {
                            item(key = "typing") { TypingIndicator() }
                        }
                    }
                }
            }

            if (notice != null) NoticePill(notice)

            Composer(
                input = input,
                onInput = { input = it },
                attachment = vm.attachment,
                uploading = vm.isUploading,
                canSend = canSend,
                onAttach = { filePicker.launch(arrayOf("*/*")) },
                onRemoveAttachment = { vm.removeAttachment() },
                onMic = startVoice,
                onSend = { if (vm.send(input)) input = "" }
            )
        }
    }

    if (vm.showKeyDialog) {
        ApiKeyDialog(
            onSave = { vm.saveKey(it) },
            onDismiss = { vm.dismissKeyDialog() },
            onGetKey = { uriHandler.openUri(API_KEY_URL) }
        )
    }
}

// ------------------------------------------------------------------------------------------
// Header + brand mark
// ------------------------------------------------------------------------------------------

@Composable
private fun Header(
    onBack: () -> Unit,
    canReset: Boolean,
    onNewChat: () -> Unit,
    onSettings: () -> Unit
) {
    val p = LocalPalette.current
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = p.text
                )
            }
            Logo(diameter = 34.dp, background = p.accent, foreground = p.onAccent)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Selenova",
                    color = p.text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp
                )
                Text(text = "Music Chat", color = p.textMuted, fontSize = 12.sp)
            }
            IconButton(onClick = onNewChat, enabled = canReset) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "New chat",
                    tint = if (canReset) p.text else p.textMuted.copy(alpha = 0.5f)
                )
            }
            IconButton(onClick = onSettings) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = p.text
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(p.border)
        )
    }
}

/** Five-bar equalizer mark inside a circle. Matches the launcher icon. */
@Composable
fun Logo(diameter: Dp, background: Color, foreground: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(diameter)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(diameter * 0.5f)) {
            val fractions = floatArrayOf(0.33f, 0.67f, 1f, 0.58f, 0.25f)
            val stroke = size.width / 9f
            val centerY = size.height / 2f
            fractions.forEachIndexed { index, fraction ->
                val x = stroke / 2f + index * 2f * stroke
                val half = (size.height * fraction) / 2f - stroke / 2f
                drawLine(
                    color = foreground,
                    start = Offset(x, centerY - half),
                    end = Offset(x, centerY + half),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

// ------------------------------------------------------------------------------------------
// Empty state
// ------------------------------------------------------------------------------------------

@Composable
private fun EmptyState(onPick: (String) -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(14.dp)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < 440.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Logo(
                diameter = if (compact) 44.dp else 60.dp,
                background = p.accent,
                foreground = p.onAccent
            )
            Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
            Text(
                text = "How can I help?",
                color = p.text,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Ask about music, artists and lyrics, or attach a file to explore it.",
                color = p.textMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            if (!compact) {
                Spacer(Modifier.height(28.dp))
                SUGGESTIONS.forEach { suggestion ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .fillMaxWidth()
                            .clip(shape)
                            .border(1.dp, p.border, shape)
                            .clickable { onPick(suggestion) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = suggestion,
                            color = p.text,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = p.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

// ------------------------------------------------------------------------------------------
// Messages
// ------------------------------------------------------------------------------------------

@Composable
private fun MessageItem(
    message: ChatMessage,
    showRetry: Boolean,
    onCopy: (String) -> Unit,
    onRetry: () -> Unit
) {
    val p = LocalPalette.current

    if (message.fromUser) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Column(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(p.accent)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                message.file?.let { file ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = p.onAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = file.displayName,
                            color = p.onAccent.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
                SelectionContainer {
                    Text(
                        text = message.text,
                        color = p.onAccent,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    } else {
        Row(modifier = Modifier.fillMaxWidth()) {
            Logo(
                diameter = 28.dp,
                background = p.accent,
                foreground = p.onAccent,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (message.isError) {
                    ErrorCard(text = message.text, showRetry = showRetry, onRetry = onRetry)
                } else {
                    SelectionContainer { MarkdownText(text = message.text) }
                    IconButton(
                        onClick = { onCopy(message.text) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy reply",
                            tint = p.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorCard(text: String, showRetry: Boolean, onRetry: () -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, p.text.copy(alpha = 0.35f), shape)
            .padding(16.dp)
    ) {
        Text(
            text = "Couldn't get a reply",
            color = p.text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(text = text, color = p.textMuted, fontSize = 14.sp, lineHeight = 20.sp)
        if (showRetry) {
            Spacer(Modifier.height(12.dp))
            PillButton(text = "Try again", onClick = onRetry)
        }
    }
}

@Composable
private fun TypingIndicator() {
    val p = LocalPalette.current
    val transition = rememberInfiniteTransition(label = "typing")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Logo(diameter = 28.dp, background = p.accent, foreground = p.onAccent)
        Spacer(Modifier.width(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until 3) {
                val alpha by transition.animateFloat(
                    initialValue = 0.2f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 600, delayMillis = i * 150),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dot$i"
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(p.text.copy(alpha = alpha))
                )
            }
        }
    }
}

@Composable
private fun NoticePill(text: String) {
    val p = LocalPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = p.onAccent,
            fontSize = 13.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(p.accent)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

// ------------------------------------------------------------------------------------------
// Composer
// ------------------------------------------------------------------------------------------

@Composable
private fun Composer(
    input: String,
    onInput: (String) -> Unit,
    attachment: UploadedFile?,
    uploading: Boolean,
    canSend: Boolean,
    onAttach: () -> Unit,
    onRemoveAttachment: () -> Unit,
    onMic: () -> Unit,
    onSend: () -> Unit
) {
    val p = LocalPalette.current
    val fieldShape = RoundedCornerShape(28.dp)
    val chipShape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        if (uploading || attachment != null) {
            Row(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clip(chipShape)
                    .background(p.surface)
                    .border(1.dp, p.border, chipShape)
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uploading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = p.text,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Uploading file…",
                        color = p.textMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(end = 12.dp, top = 8.dp, bottom = 8.dp)
                    )
                } else if (attachment != null) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = p.text,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = attachment.displayName,
                        color = p.text,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 240.dp)
                    )
                    IconButton(onClick = onRemoveAttachment, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove file",
                            tint = p.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(fieldShape)
                .background(p.surface)
                .border(1.dp, p.border, fieldShape)
                .padding(start = 4.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            IconButton(
                onClick = onAttach,
                enabled = !uploading,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AttachFile,
                    contentDescription = "Attach file",
                    tint = p.textMuted
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = onInput,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = p.text, fontSize = 15.sp, lineHeight = 22.sp),
                    cursorBrush = SolidColor(p.text),
                    maxLines = 6,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    decorationBox = { innerTextField ->
                        Box {
                            if (input.isEmpty()) {
                                Text(
                                    text = "Message Selenova",
                                    color = p.textMuted,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }

            IconButton(onClick = onMic, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice input",
                    tint = p.textMuted
                )
            }

            Spacer(Modifier.width(2.dp))

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (canSend) p.accent else p.border)
                    .clickable(enabled = canSend, role = Role.Button, onClick = onSend),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Send",
                    tint = if (canSend) p.onAccent else p.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ------------------------------------------------------------------------------------------
// API key dialog + buttons
// ------------------------------------------------------------------------------------------

@Composable
private fun ApiKeyDialog(
    onSave: (String) -> String?,
    onDismiss: () -> Unit,
    onGetKey: () -> Unit
) {
    val p = LocalPalette.current
    var key by remember { mutableStateOf("") }
    var reveal by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val cardShape = RoundedCornerShape(20.dp)
    val fieldShape = RoundedCornerShape(12.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(cardShape)
                .background(p.background)
                .border(1.dp, p.border, cardShape)
                .padding(24.dp)
        ) {
            Text(
                text = "Connect Gemini",
                color = p.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Selenova runs on your own free Google AI Studio key. " +
                        "It is stored only on this device.",
                color = p.textMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(fieldShape)
                    .border(1.dp, p.border, fieldShape),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = key,
                    onValueChange = {
                        key = it
                        error = null
                    },
                    singleLine = true,
                    textStyle = TextStyle(color = p.text, fontSize = 15.sp),
                    cursorBrush = SolidColor(p.text),
                    visualTransformation = if (reveal) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    decorationBox = { innerTextField ->
                        Box {
                            if (key.isEmpty()) {
                                Text(text = "Paste API key", color = p.textMuted, fontSize = 15.sp)
                            }
                            innerTextField()
                        }
                    }
                )
                Text(
                    text = if (reveal) "Hide" else "Show",
                    color = p.textMuted,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { reveal = !reveal }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }

            error?.let {
                Text(
                    text = it,
                    color = p.text,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Get a free key",
                color = p.text,
                fontSize = 14.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable(onClick = onGetKey)
                    .padding(vertical = 4.dp)
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillButton(text = "Cancel", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                PillButton(text = "Save", filled = true, onClick = { error = onSave(key) })
            }
        }
    }
}

@Composable
private fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false
) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (filled) Modifier.background(p.accent)
                else Modifier.border(1.dp, p.border, shape)
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (filled) p.onAccent else p.text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}