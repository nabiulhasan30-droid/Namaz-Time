package com.nabiul.namaztime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Facebook-style background gradient themes for posts.
 */
enum class FacebookBackgroundTheme(
    val id: String,
    val title: String,
    val gradientColors: List<Color>,
    val textColor: Color = Color.White
) {
    NONE(
        id = "none",
        title = "Classic",
        gradientColors = listOf(Color.Transparent, Color.Transparent),
        textColor = Color(0xFF1E293B)
    ),
    EMERALD(
        id = "emerald",
        title = "ইসলামিক সবুজ",
        gradientColors = listOf(Color(0xFF065F46), Color(0xFF047857), Color(0xFF059669)),
        textColor = Color.White
    ),
    SUNSET(
        id = "sunset",
        title = "সানসেট গোল্ড",
        gradientColors = listOf(Color(0xFFEA580C), Color(0xFFD97706), Color(0xFFBE185D)),
        textColor = Color.White
    ),
    OCEAN(
        id = "ocean",
        title = "নীল সাগর",
        gradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF0284C7)),
        textColor = Color.White
    ),
    ROYAL_PURPLE(
        id = "purple",
        title = "রয়্যাল পার্পল",
        gradientColors = listOf(Color(0xFF581C87), Color(0xFF7E22CE), Color(0xFF9333EA)),
        textColor = Color.White
    ),
    GOLDEN_DESERT(
        id = "gold",
        title = "মরুভূমি সোনালী",
        gradientColors = listOf(Color(0xFF78350F), Color(0xFFB45309), Color(0xFFD97706)),
        textColor = Color.White
    ),
    DARK_SLATE(
        id = "dark",
        title = "মধ্যরাত ডার্ক",
        gradientColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155)),
        textColor = Color.White
    ),
    ROSE_BLOOM(
        id = "rose",
        title = "গোলাপী লাল",
        gradientColors = listOf(Color(0xFF881337), Color(0xFFBE123C), Color(0xFFE11D48)),
        textColor = Color.White
    );

    companion object {
        fun fromId(id: String?): FacebookBackgroundTheme {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NONE
        }
    }
}

/**
 * Default neutral Admin avatar icon (no personal photos).
 */
@Composable
fun DefaultAdminAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    hasCustomBg: Boolean = false
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (hasCustomBg) {
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.20f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF2563EB),
                            Color(0xFF1D4ED8)
                        )
                    )
                }
            )
            .border(
                width = 1.5.dp,
                color = if (hasCustomBg) Color.White.copy(alpha = 0.85f) else Color(0xFF60A5FA).copy(alpha = 0.7f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.AdminPanelSettings,
            contentDescription = "Default Admin Avatar",
            tint = Color.White,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

/**
 * Text colors available in the post editor toolbar.
 */
data class FormatterColor(
    val name: String,
    val hex: String,
    val color: Color
)

val PRESET_FORMATTER_COLORS = listOf(
    FormatterColor("Red", "#EF4444", Color(0xFFEF4444)),
    FormatterColor("Emerald", "#10B981", Color(0xFF10B981)),
    FormatterColor("Blue", "#3B82F6", Color(0xFF3B82F6)),
    FormatterColor("Amber", "#F59E0B", Color(0xFFF59E0B)),
    FormatterColor("Purple", "#8B5CF6", Color(0xFF8B5CF6)),
    FormatterColor("Teal", "#14B8A6", Color(0xFF14B8A6)),
    FormatterColor("Pink", "#EC4899", Color(0xFFEC4899)),
    FormatterColor("Orange", "#F97316", Color(0xFFF97316)),
    FormatterColor("White", "#FFFFFF", Color(0xFFFFFFFF)),
    FormatterColor("Dark", "#0F172A", Color(0xFF0F172A))
)

/**
 * Rich text parser and formatter for Facebook-style posts.
 * Supports:
 * - <b>bold</b> or **bold**
 * - <i>italic</i> or *italic*
 * - <u>underline</u>
 * - <color=#HEX>colored text</color>
 * - <size=22>custom size text</size> (or <h1>, <h2>, <big>, <small>)
 */
object RichTextFormatter {
    private val TAG_REGEX = Regex(
        """<(/?)([a-zA-Z0-9]+)(?:[=:](["']?)([^'">]+)\3)?>""",
        RegexOption.IGNORE_CASE
    )

    private data class TagStyle(
        val tag: String,
        val spanStyle: SpanStyle
    )

    /**
     * Parses formatted rich text string into Compose AnnotatedString.
     */
    fun parseRichText(
        text: String,
        defaultColor: Color = Color.Unspecified,
        defaultFontSize: TextUnit = TextUnit.Unspecified
    ): AnnotatedString {
        if (text.isEmpty()) return AnnotatedString("")

        // Normalize Markdown **bold** and *italic*
        val normalized = text
            .replace(Regex("""\*\*(.*?)\*\*"""), "<b>$1</b>")
            .replace(Regex("""\*(.*?)\*"""), "<i>$1</i>")

        return buildAnnotatedString {
            var currentIndex = 0
            val activeStyles = mutableListOf<TagStyle>()

            val matches = TAG_REGEX.findAll(normalized).toList()
            for (match in matches) {
                val tagStart = match.range.first
                val tagEnd = match.range.last + 1

                if (tagStart > currentIndex) {
                    val segment = normalized.substring(currentIndex, tagStart)
                    appendStyledSegment(segment, activeStyles, defaultColor, defaultFontSize)
                }

                val isClose = match.groupValues[1] == "/"
                val tagName = match.groupValues[2].lowercase()
                val tagValue = match.groupValues[4].trim()

                if (isClose) {
                    val idx = activeStyles.indexOfLast { it.tag == tagName }
                    if (idx != -1) {
                        activeStyles.removeAt(idx)
                    }
                } else {
                    val style = createTagStyle(tagName, tagValue)
                    if (style != null) {
                        activeStyles.add(style)
                    }
                }

                currentIndex = tagEnd
            }

            if (currentIndex < normalized.length) {
                val remaining = normalized.substring(currentIndex)
                appendStyledSegment(remaining, activeStyles, defaultColor, defaultFontSize)
            }
        }
    }

    private fun AnnotatedString.Builder.appendStyledSegment(
        segment: String,
        activeStyles: List<TagStyle>,
        defaultColor: Color,
        defaultFontSize: TextUnit
    ) {
        if (segment.isEmpty()) return

        var fontWeight: FontWeight? = null
        var fontStyle: FontStyle? = null
        var textDecoration: TextDecoration? = null
        var color: Color = defaultColor
        var fontSize: TextUnit = defaultFontSize

        for (item in activeStyles) {
            val s = item.spanStyle
            if (s.fontWeight != null) fontWeight = s.fontWeight
            if (s.fontStyle != null) fontStyle = s.fontStyle
            if (s.textDecoration != null) textDecoration = s.textDecoration
            if (s.color != Color.Unspecified) color = s.color
            if (s.fontSize != TextUnit.Unspecified) fontSize = s.fontSize
        }

        withStyle(
            SpanStyle(
                fontWeight = fontWeight,
                fontStyle = fontStyle,
                textDecoration = textDecoration,
                color = color,
                fontSize = fontSize
            )
        ) {
            append(segment)
        }
    }

    private fun createTagStyle(tagName: String, tagValue: String): TagStyle? {
        return when (tagName) {
            "b", "strong" -> TagStyle("b", SpanStyle(fontWeight = FontWeight.Bold))
            "i", "em" -> TagStyle("i", SpanStyle(fontStyle = FontStyle.Italic))
            "u" -> TagStyle("u", SpanStyle(textDecoration = TextDecoration.Underline))
            "color", "font" -> {
                val c = parseColor(tagValue)
                if (c != null) TagStyle(tagName, SpanStyle(color = c)) else null
            }
            "size" -> {
                val sizeSp = tagValue.toIntOrNull()?.sp
                if (sizeSp != null) TagStyle("size", SpanStyle(fontSize = sizeSp)) else null
            }
            "h1" -> TagStyle("h1", SpanStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold))
            "h2" -> TagStyle("h2", SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold))
            "big" -> TagStyle("big", SpanStyle(fontSize = 20.sp))
            "small" -> TagStyle("small", SpanStyle(fontSize = 12.sp))
            else -> null
        }
    }

    /**
     * Parses color string from hex or color name.
     */
    fun parseColor(hex: String): Color? {
        return try {
            val clean = hex.removePrefix("#").trim()
            when (clean.lowercase()) {
                "red" -> Color(0xFFEF4444)
                "green", "emerald" -> Color(0xFF10B981)
                "blue" -> Color(0xFF3B82F6)
                "yellow", "gold" -> Color(0xFFF59E0B)
                "purple" -> Color(0xFF8B5CF6)
                "teal" -> Color(0xFF14B8A6)
                "pink" -> Color(0xFFEC4899)
                "orange" -> Color(0xFFF97316)
                "white" -> Color(0xFFFFFFFF)
                "black", "dark" -> Color(0xFF0F172A)
                else -> {
                    when (clean.length) {
                        6 -> Color(0xFF000000 or clean.toLong(16))
                        8 -> Color(clean.toLong(16))
                        3 -> {
                            val r = clean[0].toString().repeat(2)
                            val g = clean[1].toString().repeat(2)
                            val b = clean[2].toString().repeat(2)
                            Color(0xFF000000 or "$r$g$b".toLong(16))
                        }
                        else -> null
                    }
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Strips all tags for clean sharing and copying.
     */
    fun stripTags(text: String): String {
        return text.replace(Regex("""<[^>]+>"""), "").trim()
    }

    /**
     * Applies an opening and closing formatting tag to the selected text range in TextFieldValue.
     * If no text is selected, inserts both tags and places the cursor in between.
     */
    fun applyFormattingTag(
        currentValue: TextFieldValue,
        openTag: String,
        closeTag: String
    ): TextFieldValue {
        val text = currentValue.text
        val selection = currentValue.selection

        return if (selection.collapsed) {
            val cursor = selection.start
            val newText = text.substring(0, cursor) + openTag + closeTag + text.substring(cursor)
            val newCursor = cursor + openTag.length
            TextFieldValue(newText, TextRange(newCursor, newCursor))
        } else {
            val start = minOf(selection.start, selection.end)
            val end = maxOf(selection.start, selection.end)
            val selectedText = text.substring(start, end)
            val newText = text.substring(0, start) + openTag + selectedText + closeTag + text.substring(end)
            val newCursor = start + openTag.length + selectedText.length + closeTag.length
            TextFieldValue(newText, TextRange(newCursor, newCursor))
        }
    }

    /**
     * Clears rich text tags from the currently selected text.
     */
    fun clearFormattingOnSelection(currentValue: TextFieldValue): TextFieldValue {
        val text = currentValue.text
        val selection = currentValue.selection
        if (selection.collapsed) return currentValue

        val start = minOf(selection.start, selection.end)
        val end = maxOf(selection.start, selection.end)
        val selectedText = text.substring(start, end)
        val clean = stripTags(selectedText)
        val newText = text.substring(0, start) + clean + text.substring(end)
        return TextFieldValue(newText, TextRange(start + clean.length, start + clean.length))
    }
}
