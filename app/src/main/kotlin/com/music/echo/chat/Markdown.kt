package echo.music.iad1tya.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ------------------------------------------------------------------------------------------
// Model
// ------------------------------------------------------------------------------------------

private sealed interface Block {
    data class Paragraph(val text: String) : Block
    data class Heading(val level: Int, val text: String) : Block
    data class Bullet(val marker: String, val indent: Int, val text: String) : Block
    data class Code(val language: String, val code: String) : Block
    data class Quote(val text: String) : Block
    data class Table(val rows: List<List<String>>) : Block
    object Rule : Block
}

private val HEADING = Regex("^(#{1,6})\\s+(.*)$")
private val BULLET = Regex("^(\\s*)([-*+•]|\\d+[.)])\\s+(.*)$")
private val RULE = Regex("^(-{3,}|\\*{3,}|_{3,})$")
private val TABLE_SEPARATOR = Regex("^:?-{2,}:?$")

// ------------------------------------------------------------------------------------------
// Parsing
// ------------------------------------------------------------------------------------------

private fun parseBlocks(source: String): List<Block> {
    val out = ArrayList<Block>()
    val lines = source.replace("\r\n", "\n").split("\n")
    val paragraph = StringBuilder()

    fun flushParagraph() {
        val text = paragraph.toString().trim()
        if (text.isNotEmpty()) out.add(Block.Paragraph(text))
        paragraph.setLength(0)
    }

    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()
        val heading = HEADING.matchEntire(trimmed)
        val bullet = BULLET.matchEntire(line)

        when {
            trimmed.startsWith("```") -> {
                flushParagraph()
                val language = trimmed.removePrefix("```").trim()
                val code = ArrayList<String>()
                i++
                while (i < lines.size && !lines[i].trim().startsWith("```")) {
                    code.add(lines[i])
                    i++
                }
                out.add(Block.Code(language, code.joinToString("\n")))
            }

            trimmed.isEmpty() -> flushParagraph()

            heading != null -> {
                flushParagraph()
                out.add(Block.Heading(heading.groupValues[1].length, heading.groupValues[2].trim()))
            }

            RULE.matches(trimmed) -> {
                flushParagraph()
                out.add(Block.Rule)
            }

            trimmed.startsWith("|") -> {
                flushParagraph()
                val rows = ArrayList<List<String>>()
                while (i < lines.size && lines[i].trim().startsWith("|")) {
                    val cells = lines[i].trim().trim('|').split("|").map { it.trim() }
                    if (!cells.all { TABLE_SEPARATOR.matches(it) }) rows.add(cells)
                    i++
                }
                i-- // the outer loop advances past the last table line
                if (rows.isNotEmpty()) out.add(Block.Table(rows))
            }

            trimmed.startsWith(">") -> {
                flushParagraph()
                val quote = ArrayList<String>()
                while (i < lines.size && lines[i].trim().startsWith(">")) {
                    quote.add(lines[i].trim().removePrefix(">").trim())
                    i++
                }
                i--
                out.add(Block.Quote(quote.joinToString("\n")))
            }

            bullet != null -> {
                flushParagraph()
                val marker = bullet.groupValues[2]
                out.add(
                    Block.Bullet(
                        marker = if (marker.first().isDigit()) marker else "•",
                        indent = bullet.groupValues[1].length / 2,
                        text = bullet.groupValues[3].trim()
                    )
                )
            }

            else -> {
                // Keep single line breaks: they matter for lyrics and poetry.
                if (paragraph.isNotEmpty()) paragraph.append('\n')
                paragraph.append(trimmed)
            }
        }
        i++
    }
    flushParagraph()
    return out
}

/** Inline styling: **bold**, *italic*, `code` and [links](url) (link text only). */
private fun AnnotatedString.Builder.appendInline(src: String, codeBackground: Color) {
    var i = 0
    while (i < src.length) {
        val c = src[i]

        if (src.startsWith("**", i)) {
            val end = src.indexOf("**", i + 2)
            if (end > i + 2) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    appendInline(src.substring(i + 2, end), codeBackground)
                }
                i = end + 2
                continue
            }
        }

        if (c == '`') {
            val end = src.indexOf('`', i + 1)
            if (end > i + 1) {
                withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        background = codeBackground
                    )
                ) {
                    append(src.substring(i + 1, end))
                }
                i = end + 1
                continue
            }
        }

        if (c == '*' && i + 1 < src.length && !src[i + 1].isWhitespace()) {
            val end = src.indexOf('*', i + 1)
            if (end > i + 1 && !src[end - 1].isWhitespace()) {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    appendInline(src.substring(i + 1, end), codeBackground)
                }
                i = end + 1
                continue
            }
        }

        if (c == '[') {
            val mid = src.indexOf("](", i + 1)
            val close = if (mid > i) src.indexOf(')', mid + 2) else -1
            if (mid > i + 1 && close > mid) {
                withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                    append(src.substring(i + 1, mid))
                }
                i = close + 1
                continue
            }
        }

        append(c)
        i++
    }
}

private fun styled(text: String, codeBackground: Color): AnnotatedString =
    buildAnnotatedString { appendInline(text, codeBackground) }

// ------------------------------------------------------------------------------------------
// UI
// ------------------------------------------------------------------------------------------

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val blocks = remember(text) { parseBlocks(text) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (block in blocks) {
            when (block) {
                is Block.Paragraph -> Text(
                    text = styled(block.text, p.surface),
                    color = p.text,
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )

                is Block.Heading -> Text(
                    text = styled(block.text, p.surface),
                    color = p.text,
                    fontSize = (if (block.level == 1) 20 else if (block.level == 2) 18 else 16).sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                is Block.Bullet -> Row(modifier = Modifier.padding(start = (block.indent * 16).dp)) {
                    Text(
                        text = block.marker,
                        color = p.textMuted,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        modifier = Modifier.widthIn(min = 22.dp)
                    )
                    Text(
                        text = styled(block.text, p.surface),
                        color = p.text,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                is Block.Quote -> Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(p.border)
                    )
                    Text(
                        text = styled(block.text, p.surface),
                        color = p.textMuted,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                is Block.Code -> CodeBlock(block.language, block.code)

                is Block.Table -> TableBlock(block.rows)

                Block.Rule -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(p.border)
                )
            }
        }
    }
}

@Composable
private fun CodeBlock(language: String, code: String) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(p.surface)
            .border(1.dp, p.border, shape)
    ) {
        if (language.isNotBlank()) {
            Text(
                text = language,
                color = p.textMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 14.dp, top = 10.dp)
            )
        }
        Box(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(14.dp)) {
            Text(
                text = code,
                color = p.text,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                softWrap = false
            )
        }
    }
}

@Composable
private fun TableBlock(rows: List<List<String>>) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(12.dp)
    val columns = rows.maxOf { it.size }
    val widths = List(columns) { column ->
        val longest = rows.maxOf { row -> row.getOrNull(column)?.length ?: 0 }
        (longest * 7 + 28).coerceIn(72, 240).dp
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, p.border, shape)
            .horizontalScroll(rememberScrollState())
    ) {
        Column {
            rows.forEachIndexed { rowIndex, row ->
                Row(modifier = Modifier.background(if (rowIndex == 0) p.surface else p.background)) {
                    for (column in 0 until columns) {
                        Text(
                            text = styled(row.getOrNull(column).orEmpty(), p.surface),
                            color = p.text,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            fontWeight = if (rowIndex == 0) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier
                                .width(widths[column])
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
                if (rowIndex < rows.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(widths.fold(0.dp) { acc, w -> acc + w })
                            .height(1.dp)
                            .background(p.border)
                    )
                }
            }
        }
    }
}
