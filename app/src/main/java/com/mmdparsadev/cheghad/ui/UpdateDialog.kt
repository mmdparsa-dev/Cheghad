package com.mmdparsadev.cheghad.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mmdparsadev.cheghad.BuildConfig
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.update.GitHubRelease
import com.mmdparsadev.cheghad.data.update.UpdateManager
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import kotlinx.coroutines.launch

@Composable
fun UpdateDialog(
    release: GitHubRelease,
    digitType: String = "fa",
    onDismiss: () -> Unit
) {
    if (!BuildConfig.ENABLE_SELF_UPDATE) {
        SideEffect { onDismiss() }
        return
    }
    val context = LocalContext.current
    val resources = LocalResources.current
    val isTv = isTvDevice()
    val coroutineScope = rememberCoroutineScope()

    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val apkAsset = remember(release) {
        release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
    }

    Dialog(
        onDismissRequest = {
            if (!isDownloading) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isDownloading,
            dismissOnClickOutside = !isDownloading,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(if (isTv) 0.65f else 0.92f)
                .widthIn(max = 560.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.update_dialog_title),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.version_label, release.tagName),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.update_changes_title),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(8.dp))

                val bodyText = release.body.takeIf { !it.isNullOrBlank() }
                    ?: stringResource(R.string.update_no_changelog)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 90.dp, max = 220.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ) {
                    MarkdownContent(
                        markdown = bodyText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (isDownloading) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LinearWavyProgressIndicator(
                            progress = { downloadProgress / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.update_downloading, downloadProgress),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                if (!isDownloading) {
                    val primaryFocus = rememberTvFocusState(
                        isTv = isTv,
                        focusedScale = 1.03f,
                        focusedBorderWidth = 2.5.dp,
                        unfocusedBorderWidth = 0.dp,
                        focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
                        unfocusedBorderColor = Color.Transparent
                    )
                    Button(
                        onClick = {
                            if (BuildConfig.ENABLE_SELF_UPDATE && apkAsset != null) {
                                isDownloading = true
                                errorMessage = null
                                downloadProgress = 0

                                coroutineScope.launch {
                                    val result = UpdateManager.downloadApk(
                                        context = context,
                                        downloadUrl = apkAsset.downloadUrl,
                                        onProgress = { progress ->
                                            downloadProgress = progress
                                        }
                                    )

                                    isDownloading = false
                                    result.fold(
                                        onSuccess = { apkFile ->
                                            val installed =
                                                UpdateManager.installApk(context, apkFile)
                                            if (installed) {
                                                onDismiss()
                                            } else {
                                                UpdateManager.openWebPage(context, release.htmlUrl)
                                                onDismiss()
                                            }
                                        },
                                        onFailure = { _ ->
                                            errorMessage =
                                                resources.getString(R.string.update_error_download)
                                        }
                                    )
                                }
                            } else {
                                UpdateManager.openWebPage(context, release.htmlUrl)
                                onDismiss()
                            }
                        },
                        interactionSource = primaryFocus.interactionSource,
                        border = if (primaryFocus.isFocused) {
                            BorderStroke(primaryFocus.borderWidth, primaryFocus.borderColor)
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .scale(primaryFocus.scale),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (apkAsset != null) Icons.Default.Download else Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (apkAsset != null) stringResource(R.string.update_download_auto) else stringResource(
                                R.string.update_download_github
                            ),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val secondaryFocus = rememberTvFocusState(
                        isTv = isTv,
                        focusedScale = 1.03f,
                        focusedBorderWidth = 2.5.dp,
                        unfocusedBorderWidth = 1.dp,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                    OutlinedButton(
                        onClick = onDismiss,
                        interactionSource = secondaryFocus.interactionSource,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .scale(secondaryFocus.scale),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            secondaryFocus.borderWidth,
                            secondaryFocus.borderColor
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.update_not_now),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
