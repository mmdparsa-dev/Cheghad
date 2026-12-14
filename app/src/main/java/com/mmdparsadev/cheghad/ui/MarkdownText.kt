package com.mmdparsadev.cheghad.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.ui.theme.VazirFontFamily
import com.mmdparsadev.cheghad.ui.theme.defaultPlatformStyle

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    linkColor: Color = MaterialTheme.colorScheme.primary,
    onLinkClick: ((String) -> Unit)? = null
) {
    MarkdownContent(
        markdown = markdown,
        modifier = modifier,
        color = color,
        linkColor = linkColor,
        onLinkClick = onLinkClick
    )
}

@Composable
fun MarkdownContent(
    markdown: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    linkColor: Color = MaterialTheme.colorScheme.primary,
    onLinkClick: ((String) -> Unit)? = null
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> {
                    MarkdownHeadingView(
                        block = block,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        linkColor = linkColor,
                        onLinkClick = onLinkClick,
                        uriHandler = uriHandler
                    )
                }

                is MarkdownBlock.Paragraph -> {
                    MarkdownParagraphView(
                        block = block,
                        color = color,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        linkColor = linkColor,
                        onLinkClick = onLinkClick,
                        uriHandler = uriHandler
                    )
                }

                is MarkdownBlock.BulletItem -> {
                    MarkdownBulletItemView(
                        block = block,
                        color = color,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        linkColor = linkColor,
                        onLinkClick = onLinkClick,
                        uriHandler = uriHandler
                    )
                }

                is MarkdownBlock.NumberedItem -> {
                    MarkdownNumberedItemView(
                        block = block,
                        color = color,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        linkColor = linkColor,
                        onLinkClick = onLinkClick,
                        uriHandler = uriHandler
                    )
                }

                is MarkdownBlock.TaskItem -> {
                    MarkdownTaskItemView(
                        block = block,
                        color = color,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        linkColor = linkColor,
                        onLinkClick = onLinkClick,
                        uriHandler = uriHandler
                    )
                }

                is MarkdownBlock.Blockquote -> {
                    MarkdownBlockquoteView(
                        block = block,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        linkColor = linkColor,
                        onLinkClick = onLinkClick,
                        uriHandler = uriHandler
                    )
                }

                is MarkdownBlock.CodeBlock -> {
                    MarkdownCodeBlockView(block = block)
                }

                is MarkdownBlock.Divider -> {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        thickness = 1.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkdownHeadingView(
    block: MarkdownBlock.Heading,
    primaryColor: Color,
    linkColor: Color,
    onLinkClick: ((String) -> Unit)?,
    uriHandler: UriHandler
) {
    val fontSize = when (block.level) {
        1 -> 17.sp
        2 -> 15.sp
        3 -> 14.sp
        4 -> 13.5.sp
        else -> 12.5.sp
    }
    val fontWeight = when (block.level) {
        1, 2 -> FontWeight.Bold
        3, 4 -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }
    val fontColor = when (block.level) {
        1, 3 -> primaryColor
        2 -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val topPadding = when (block.level) {
        1 -> 10.dp
        2 -> 8.dp
        3 -> 6.dp
        4 -> 4.dp
        else -> 2.dp
    }

    val annotated = remember(block.text, primaryColor, linkColor) {
        buildMarkdownAnnotatedString(
            text = block.text,
            primaryColor = primaryColor,
            linkColor = linkColor,
            codeBgColor = primaryColor.copy(alpha = 0.12f),
            codeTextColor = primaryColor,
            onLinkClick = onLinkClick,
            uriHandler = uriHandler
        )
    }

    Text(
        text = annotated,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = fontColor,
        fontFamily = VazirFontFamily,
        style = LocalTextStyle.current.copy(
            textDirection = TextDirection.Content,
            platformStyle = defaultPlatformStyle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topPadding, bottom = 2.dp)
    )
}

@Composable
private fun MarkdownParagraphView(
    block: MarkdownBlock.Paragraph,
    color: Color,
    primaryColor: Color,
    linkColor: Color,
    onLinkClick: ((String) -> Unit)?,
    uriHandler: UriHandler
) {
    val codeBgColor = MaterialTheme.colorScheme.surfaceVariant
    val codeTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val annotated = remember(block.text, primaryColor, linkColor, codeBgColor, codeTextColor) {
        buildMarkdownAnnotatedString(
            text = block.text,
            primaryColor = primaryColor,
            linkColor = linkColor,
            codeBgColor = codeBgColor,
            codeTextColor = codeTextColor,
            onLinkClick = onLinkClick,
            uriHandler = uriHandler
        )
    }

    Text(
        text = annotated,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        color = color,
        fontFamily = VazirFontFamily,
        style = LocalTextStyle.current.copy(
            textDirection = TextDirection.Content,
            platformStyle = defaultPlatformStyle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    )
}

@Composable
private fun MarkdownBulletItemView(
    block: MarkdownBlock.BulletItem,
    color: Color,
    primaryColor: Color,
    linkColor: Color,
    onLinkClick: ((String) -> Unit)?,
    uriHandler: UriHandler
) {
    val codeBgColor = MaterialTheme.colorScheme.surfaceVariant
    val codeTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val annotated = remember(block.text, primaryColor, linkColor, codeBgColor, codeTextColor) {
        buildMarkdownAnnotatedString(
            text = block.text,
            primaryColor = primaryColor,
            linkColor = linkColor,
            codeBgColor = codeBgColor,
            codeTextColor = codeTextColor,
            onLinkClick = onLinkClick,
            uriHandler = uriHandler
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (block.depth * 14).dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp, end = 8.dp, start = 2.dp)
                .size(5.dp)
                .background(primaryColor, CircleShape)
        )
        Text(
            text = annotated,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = color,
            fontFamily = VazirFontFamily,
            style = LocalTextStyle.current.copy(
                textDirection = TextDirection.Content,
                platformStyle = defaultPlatformStyle
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MarkdownNumberedItemView(
    block: MarkdownBlock.NumberedItem,
    color: Color,
    primaryColor: Color,
    linkColor: Color,
    onLinkClick: ((String) -> Unit)?,
    uriHandler: UriHandler
) {
    val codeBgColor = MaterialTheme.colorScheme.surfaceVariant
    val codeTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val annotated = remember(block.text, primaryColor, linkColor, codeBgColor, codeTextColor) {
        buildMarkdownAnnotatedString(
            text = block.text,
            primaryColor = primaryColor,
            linkColor = linkColor,
            codeBgColor = codeBgColor,
            codeTextColor = codeTextColor,
            onLinkClick = onLinkClick,
            uriHandler = uriHandler
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (block.depth * 14).dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "${block.number}.",
            fontSize = 13.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
            color = primaryColor,
            fontFamily = VazirFontFamily,
            modifier = Modifier.padding(end = 6.dp)
        )
        Text(
            text = annotated,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = color,
            fontFamily = VazirFontFamily,
            style = LocalTextStyle.current.copy(
                textDirection = TextDirection.Content,
                platformStyle = defaultPlatformStyle
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MarkdownTaskItemView(
    block: MarkdownBlock.TaskItem,
    color: Color,
    primaryColor: Color,
    linkColor: Color,
    onLinkClick: ((String) -> Unit)?,
    uriHandler: UriHandler
) {
    val codeBgColor = MaterialTheme.colorScheme.surfaceVariant
    val codeTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val annotated = remember(block.text, primaryColor, linkColor, codeBgColor, codeTextColor) {
        buildMarkdownAnnotatedString(
            text = block.text,
            primaryColor = primaryColor,
            linkColor = linkColor,
            codeBgColor = codeBgColor,
            codeTextColor = codeTextColor,
            onLinkClick = onLinkClick,
            uriHandler = uriHandler
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (block.depth * 14).dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp, end = 8.dp, start = 2.dp)
                .size(16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    if (block.isChecked) primaryColor
                    else MaterialTheme.colorScheme.surfaceVariant
                )
                .border(
                    width = 1.dp,
                    color = if (block.isChecked) primaryColor
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (block.isChecked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        Text(
            text = annotated,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = if (block.isChecked) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f) else color,
            textDecoration = if (block.isChecked) TextDecoration.LineThrough else null,
            fontFamily = VazirFontFamily,
            style = LocalTextStyle.current.copy(
                textDirection = TextDirection.Content,
                platformStyle = defaultPlatformStyle
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MarkdownBlockquoteView(
    block: MarkdownBlock.Blockquote,
    primaryColor: Color,
    linkColor: Color,
    onLinkClick: ((String) -> Unit)?,
    uriHandler: UriHandler
) {
    val codeBgColor = MaterialTheme.colorScheme.surfaceVariant
    val codeTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val annotated = remember(block.text, primaryColor, linkColor, codeBgColor, codeTextColor) {
        buildMarkdownAnnotatedString(
            text = block.text,
            primaryColor = primaryColor,
            linkColor = linkColor,
            codeBgColor = codeBgColor,
            codeTextColor = codeTextColor,
            onLinkClick = onLinkClick,
            uriHandler = uriHandler
        )
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(20.dp)
                    .background(primaryColor, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = annotated,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = VazirFontFamily,
                style = LocalTextStyle.current.copy(
                    textDirection = TextDirection.Content,
                    platformStyle = defaultPlatformStyle
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MarkdownCodeBlockView(
    block: MarkdownBlock.CodeBlock
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            if (!block.language.isNullOrBlank()) {
                Text(
                    text = block.language.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Text(
                    text = block.code,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
