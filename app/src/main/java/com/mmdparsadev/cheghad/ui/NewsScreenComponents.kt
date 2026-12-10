package com.mmdparsadev.cheghad.ui

import android.content.Intent
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.NewsArticle
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.utils.formatTimeAgo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NewsArticleDetailBottomSheet(
    article: NewsArticle,
    isEnglish: Boolean,
    isTv: Boolean,
    onOpenArticle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val detailSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = detailSheetState
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isTv) Modifier.widthIn(max = 680.dp) else Modifier)
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = article.agency.brandColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isEnglish) article.agency.nameEn else article.agency.nameFa,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = article.agency.brandColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = formatTimeAgo(context, article.pubTimestamp),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = article.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = article.summary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                val readBtnFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.03f,
                    focusedBorderWidth = 2.5.dp,
                    unfocusedBorderWidth = 0.dp,
                    focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
                    unfocusedBorderColor = Color.Transparent
                )
                val shareBtnFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.05f,
                    focusedBorderWidth = 2.5.dp,
                    unfocusedBorderWidth = 0.dp,
                    unfocusedBorderColor = Color.Transparent
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onOpenArticle(article.link) },
                        interactionSource = readBtnFocus.interactionSource,
                        border = if (readBtnFocus.isFocused) BorderStroke(readBtnFocus.borderWidth, readBtnFocus.borderColor) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .scale(readBtnFocus.scale),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.news_read_more))
                    }

                    FilledTonalButton(
                        onClick = {
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, "${article.title}\n\n${article.link}")
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(shareIntent, article.title))
                        },
                        interactionSource = shareBtnFocus.interactionSource,
                        border = if (shareBtnFocus.isFocused) BorderStroke(shareBtnFocus.borderWidth, shareBtnFocus.borderColor) else null,
                        modifier = Modifier
                            .height(48.dp)
                            .scale(shareBtnFocus.scale),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun NewsArticleCard(
    article: NewsArticle,
    isEnglish: Boolean,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onShare: () -> Unit,
    onClick: () -> Unit
) {
    val isTv = isTvDevice()
    val tvFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.02f,
        focusedBorderWidth = 2.5.dp,
        unfocusedBorderWidth = 1.dp,
        unfocusedBorderColor = Color.Transparent
    )
    Card(
        onClick = onClick,
        interactionSource = tvFocus.interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (tvFocus.isFocused) 2f else 0f)
            .scale(tvFocus.scale),
        shape = RoundedCornerShape(28.dp),
        border = if (tvFocus.isFocused) BorderStroke(tvFocus.borderWidth, tvFocus.borderColor) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (tvFocus.isFocused) {
                MaterialTheme.colorScheme.surfaceContainerHighest
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(article.agency.brandColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEnglish) article.agency.nameEn else article.agency.nameFa,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = article.agency.brandColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "•  ${formatTimeAgo(LocalContext.current, article.pubTimestamp)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }

                Row {
                    TvFocusableIconButton(
                        onClick = onBookmarkToggle,
                        isTv = isTv,
                        modifier = Modifier.size(if (isTv) 36.dp else 32.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TvFocusableIconButton(
                        onClick = onShare,
                        isTv = isTv,
                        modifier = Modifier.size(if (isTv) 36.dp else 32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = article.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = article.summary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )
        }
    }
}
