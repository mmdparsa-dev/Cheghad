package com.mmdparsadev.cheghad.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class BulletItem(val depth: Int, val text: String) : MarkdownBlock
    data class NumberedItem(val depth: Int, val number: String, val text: String) : MarkdownBlock
    data class TaskItem(val depth: Int, val isChecked: Boolean, val text: String) : MarkdownBlock
    data class Blockquote(val text: String) : MarkdownBlock
    data class CodeBlock(val language: String?, val code: String) : MarkdownBlock
    data object Divider : MarkdownBlock
}

fun parseMarkdownBlocks(markdown: String): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    val lines = markdown.lines()
    var i = 0
    val totalLines = lines.size

    var inCodeBlock = false
    var codeBlockLang: String? = null
    val codeBlockLines = mutableListOf<String>()

    while (i < totalLines) {
        val line = lines[i]
        val trimmed = line.trim()

        if (trimmed.startsWith("```")) {
            if (inCodeBlock) {
                blocks.add(
                    MarkdownBlock.CodeBlock(
                        language = codeBlockLang,
                        code = codeBlockLines.joinToString("\n")
                    )
                )
                codeBlockLines.clear()
                codeBlockLang = null
                inCodeBlock = false
            } else {
                inCodeBlock = true
                val lang = trimmed.removePrefix("```").trim()
                codeBlockLang = lang.ifEmpty { null }
            }
            i++
            continue
        }

        if (inCodeBlock) {
            codeBlockLines.add(line)
            i++
            continue
        }

        if (trimmed.isEmpty()) {
            i++
            continue
        }

        if (trimmed.matches(Regex("^(?:[-*_]\\s*){3,}$"))) {
            blocks.add(MarkdownBlock.Divider)
            i++
            continue
        }

        val headingMatch = Regex("^(#{1,6})\\s+(.*)$").matchEntire(trimmed)
        if (headingMatch != null) {
            val level = headingMatch.groupValues[1].length
            val headingText = headingMatch.groupValues[2].trim()
            blocks.add(MarkdownBlock.Heading(level, headingText))
            i++
            continue
        }

        val taskMatch = Regex("^(\\s*)[-*+]\\s+\\[([ xX])\\]\\s+(.*)$").matchEntire(line)
        if (taskMatch != null) {
            val depth = (taskMatch.groupValues[1].length / 2).coerceIn(0, 4)
            val isChecked = taskMatch.groupValues[2].equals("x", ignoreCase = true)
            val taskText = taskMatch.groupValues[3].trim()
            blocks.add(MarkdownBlock.TaskItem(depth, isChecked, taskText))
            i++
            continue
        }

        val bulletMatch = Regex("^(\\s*)[-*+]\\s+(.*)$").matchEntire(line)
        if (bulletMatch != null) {
            val depth = (bulletMatch.groupValues[1].length / 2).coerceIn(0, 4)
            val bulletText = bulletMatch.groupValues[2].trim()
            blocks.add(MarkdownBlock.BulletItem(depth, bulletText))
            i++
            continue
        }

        val numberedMatch = Regex("^(\\s*)(\\d+)[.)]\\s+(.*)$").matchEntire(line)
        if (numberedMatch != null) {
            val depth = (numberedMatch.groupValues[1].length / 2).coerceIn(0, 4)
            val number = numberedMatch.groupValues[2]
            val itemText = numberedMatch.groupValues[3].trim()
            blocks.add(MarkdownBlock.NumberedItem(depth, number, itemText))
            i++
            continue
        }

        if (trimmed.startsWith(">")) {
            val quoteLines = mutableListOf<String>()
            quoteLines.add(trimmed.removePrefix(">").trim())
            i++
            while (i < totalLines) {
                val nextTrimmed = lines[i].trim()
                if (nextTrimmed.startsWith(">")) {
                    quoteLines.add(nextTrimmed.removePrefix(">").trim())
                    i++
                } else if (nextTrimmed.isNotEmpty() && !nextTrimmed.startsWith("#") && !nextTrimmed.startsWith(
                        "```"
                    )
                ) {
                    quoteLines.add(nextTrimmed)
                    i++
                } else {
                    break
                }
            }
            blocks.add(MarkdownBlock.Blockquote(quoteLines.joinToString("\n")))
            continue
        }

        val paragraphLines = mutableListOf<String>()
        paragraphLines.add(trimmed)
        i++
        while (i < totalLines) {
            val nextLine = lines[i]
            val nextTrimmed = nextLine.trim()
            if (nextTrimmed.isEmpty() ||
                nextTrimmed.startsWith("#") ||
                nextTrimmed.startsWith("```") ||
                nextTrimmed.startsWith(">") ||
                nextTrimmed.matches(Regex("^(?:[-*_]\\s*){3,}$")) ||
                Regex("^(\\s*)[-*+]\\s+").containsMatchIn(nextLine) ||
                Regex("^(\\s*)(\\d+)[.)]\\s+").containsMatchIn(nextLine)
            ) {
                break
            }
            paragraphLines.add(nextTrimmed)
            i++
        }
        blocks.add(MarkdownBlock.Paragraph(paragraphLines.joinToString(" ")))
    }

    if (inCodeBlock && codeBlockLines.isNotEmpty()) {
        blocks.add(
            MarkdownBlock.CodeBlock(
                language = codeBlockLang,
                code = codeBlockLines.joinToString("\n")
            )
        )
    }

    return blocks
}

fun buildMarkdownAnnotatedString(
    text: String,
    primaryColor: Color,
    linkColor: Color,
    codeBgColor: Color,
    codeTextColor: Color,
    onLinkClick: ((String) -> Unit)? = null,
    uriHandler: UriHandler? = null
): AnnotatedString {
    return buildAnnotatedString {
        parseInline(
            text = text,
            start = 0,
            end = text.length,
            primaryColor = primaryColor,
            linkColor = linkColor,
            codeBgColor = codeBgColor,
            codeTextColor = codeTextColor,
            onLinkClick = onLinkClick,
            uriHandler = uriHandler
        )
    }
}

private fun AnnotatedString.Builder.parseInline(
    text: String,
    start: Int,
    end: Int,
    primaryColor: Color,
    linkColor: Color,
    codeBgColor: Color,
    codeTextColor: Color,
    onLinkClick: ((String) -> Unit)?,
    uriHandler: UriHandler?
) {
    var index = start
    while (index < end) {
        val ch = text[index]

        if (ch == '`') {
            val closeIndex = text.indexOf('`', index + 1)
            if (closeIndex in (index + 1) until end) {
                val codeContent = text.substring(index + 1, closeIndex)
                pushStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        background = codeBgColor,
                        color = codeTextColor
                    )
                )
                append(" $codeContent ")
                pop()
                index = closeIndex + 1
                continue
            }
        }

        if (ch == '[') {
            val closeBracket = text.indexOf(']', index + 1)
            if (closeBracket in (index + 1) until end && closeBracket + 1 < end && text[closeBracket + 1] == '(') {
                val closeParen = text.indexOf(')', closeBracket + 2)
                if (closeParen in (closeBracket + 2)..end) {
                    val label = text.substring(index + 1, closeBracket)
                    val url = text.substring(closeBracket + 2, closeParen).trim()

                    val linkAnnotation = LinkAnnotation.Url(
                        url = url,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = linkColor,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.Medium
                            )
                        ),
                        linkInteractionListener = LinkInteractionListener { annotation ->
                            if (annotation is LinkAnnotation.Url) {
                                if (onLinkClick != null) {
                                    onLinkClick(annotation.url)
                                } else {
                                    try {
                                        uriHandler?.openUri(annotation.url)
                                    } catch (_: Exception) {
                                    }
                                }
                            }
                        }
                    )

                    pushLink(linkAnnotation)
                    parseInline(
                        text = label,
                        start = 0,
                        end = label.length,
                        primaryColor = primaryColor,
                        linkColor = linkColor,
                        codeBgColor = codeBgColor,
                        codeTextColor = codeTextColor,
                        onLinkClick = onLinkClick,
                        uriHandler = uriHandler
                    )
                    pop()
                    index = closeParen + 1
                    continue
                }
            }
        }

        if (ch == '~' && index + 1 < end && text[index + 1] == '~') {
            val closeIndex = text.indexOf("~~", index + 2)
            if (closeIndex in (index + 2) until end) {
                pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                parseInline(
                    text = text.substring(index + 2, closeIndex),
                    start = 0,
                    end = closeIndex - (index + 2),
                    primaryColor = primaryColor,
                    linkColor = linkColor,
                    codeBgColor = codeBgColor,
                    codeTextColor = codeTextColor,
                    onLinkClick = onLinkClick,
                    uriHandler = uriHandler
                )
                pop()
                index = closeIndex + 2
                continue
            }
        }

        if ((ch == '*' || ch == '_') && index + 2 < end && text[index + 1] == ch && text[index + 2] == ch) {
            val delim = "$ch$ch$ch"
            val closeIndex = text.indexOf(delim, index + 3)
            if (closeIndex in (index + 3) until end) {
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic))
                parseInline(
                    text = text.substring(index + 3, closeIndex),
                    start = 0,
                    end = closeIndex - (index + 3),
                    primaryColor = primaryColor,
                    linkColor = linkColor,
                    codeBgColor = codeBgColor,
                    codeTextColor = codeTextColor,
                    onLinkClick = onLinkClick,
                    uriHandler = uriHandler
                )
                pop()
                index = closeIndex + 3
                continue
            }
        }

        if ((ch == '*' || ch == '_') && index + 1 < end && text[index + 1] == ch) {
            val delim = "$ch$ch"
            val closeIndex = text.indexOf(delim, index + 2)
            if (closeIndex in (index + 2) until end) {
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                parseInline(
                    text = text.substring(index + 2, closeIndex),
                    start = 0,
                    end = closeIndex - (index + 2),
                    primaryColor = primaryColor,
                    linkColor = linkColor,
                    codeBgColor = codeBgColor,
                    codeTextColor = codeTextColor,
                    onLinkClick = onLinkClick,
                    uriHandler = uriHandler
                )
                pop()
                index = closeIndex + 2
                continue
            }
        }

        if (ch == '*') {
            val closeIndex = text.indexOf('*', index + 1)
            if (closeIndex in (index + 1) until end) {
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                parseInline(
                    text = text.substring(index + 1, closeIndex),
                    start = 0,
                    end = closeIndex - (index + 1),
                    primaryColor = primaryColor,
                    linkColor = linkColor,
                    codeBgColor = codeBgColor,
                    codeTextColor = codeTextColor,
                    onLinkClick = onLinkClick,
                    uriHandler = uriHandler
                )
                pop()
                index = closeIndex + 1
                continue
            }
        }

        if (ch == '_') {
            val isStartOfWord = index == start || text[index - 1].isWhitespace()
            if (isStartOfWord) {
                val closeIndex = text.indexOf('_', index + 1)
                if (closeIndex in (index + 1) until end) {
                    val isEndOfWord =
                        closeIndex + 1 == end || text[closeIndex + 1].isWhitespace() || !text[closeIndex + 1].isLetterOrDigit()
                    if (isEndOfWord) {
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                        parseInline(
                            text = text.substring(index + 1, closeIndex),
                            start = 0,
                            end = closeIndex - (index + 1),
                            primaryColor = primaryColor,
                            linkColor = linkColor,
                            codeBgColor = codeBgColor,
                            codeTextColor = codeTextColor,
                            onLinkClick = onLinkClick,
                            uriHandler = uriHandler
                        )
                        pop()
                        index = closeIndex + 1
                        continue
                    }
                }
            }
        }

        if (text.startsWith("http://", index) || text.startsWith("https://", index)) {
            var urlEnd = index
            while (urlEnd < end && !text[urlEnd].isWhitespace() && text[urlEnd] !in "()<>[]\"'") {
                urlEnd++
            }
            while (urlEnd > index && text[urlEnd - 1] in ".,;:!?") {
                urlEnd--
            }
            if (urlEnd > index) {
                val rawUrl = text.substring(index, urlEnd)
                val linkAnnotation = LinkAnnotation.Url(
                    url = rawUrl,
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline
                        )
                    ),
                    linkInteractionListener = LinkInteractionListener { annotation ->
                        if (annotation is LinkAnnotation.Url) {
                            if (onLinkClick != null) {
                                onLinkClick(annotation.url)
                            } else {
                                try {
                                    uriHandler?.openUri(annotation.url)
                                } catch (_: Exception) {
                                }
                            }
                        }
                    }
                )
                pushLink(linkAnnotation)
                append(rawUrl)
                pop()
                index = urlEnd
                continue
            }
        }

        if (ch == '@' && (index == start || text[index - 1].isWhitespace() || text[index - 1] in "([<")) {
            var mentionEnd = index + 1
            while (mentionEnd < end && (text[mentionEnd].isLetterOrDigit() || text[mentionEnd] == '-' || text[mentionEnd] == '_')) {
                mentionEnd++
            }
            if (mentionEnd > index + 1) {
                val username = text.substring(index + 1, mentionEnd)
                val profileUrl = "https://github.com/$username"
                val linkAnnotation = LinkAnnotation.Url(
                    url = profileUrl,
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = primaryColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    ),
                    linkInteractionListener = LinkInteractionListener { annotation ->
                        if (annotation is LinkAnnotation.Url) {
                            if (onLinkClick != null) {
                                onLinkClick(annotation.url)
                            } else {
                                try {
                                    uriHandler?.openUri(annotation.url)
                                } catch (_: Exception) {
                                }
                            }
                        }
                    }
                )
                pushLink(linkAnnotation)
                append("@$username")
                pop()
                index = mentionEnd
                continue
            }
        }

        if (ch == '#' && (index == start || text[index - 1].isWhitespace() || text[index - 1] in "([<")) {
            var issueEnd = index + 1
            while (issueEnd < end && text[issueEnd].isDigit()) {
                issueEnd++
            }
            if (issueEnd > index + 1) {
                val issueNum = text.substring(index, issueEnd)
                pushStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.SemiBold))
                append(issueNum)
                pop()
                index = issueEnd
                continue
            }
        }

        append(ch)
        index++
    }
}
