package com.mmdparsadev.cheghad.ui.settings

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.api.NetworkProxyManager
import com.mmdparsadev.cheghad.data.api.ProxyConfig
import com.mmdparsadev.cheghad.data.api.ProxyProtocol
import com.mmdparsadev.cheghad.data.api.ProxyTestResult
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import kotlinx.coroutines.launch

@Composable
fun ProxySettingsCard(
    config: ProxyConfig,
    onConfigChanged: (ProxyConfig) -> Unit,
    digitType: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val isTv = isTvDevice()
    val fontFamily = getFontFamilyForText()
    val scope = rememberCoroutineScope()

    var selectedType by remember(config.type) { mutableStateOf(config.type) }
    val hostState = remember(config.host) {
        TextFieldState(config.host, TextRange(config.host.length))
    }
    val portState = remember(config.port) {
        val text = config.port.toString()
        TextFieldState(text, TextRange(text.length))
    }
    val usernameState = remember(config.username) {
        TextFieldState(config.username, TextRange(config.username.length))
    }
    val passwordState = remember(config.password) {
        TextFieldState(config.password, TextRange(config.password.length))
    }
    var showAuth by remember {
        mutableStateOf(config.username.isNotBlank() || config.password.isNotBlank())
    }
    var isTesting by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<ProxyTestResult?>(null) }

    LaunchedEffect(config.enabled) {
        if (!config.enabled) testResult = null
    }

    fun buildDraftConfig(enabled: Boolean = config.enabled): ProxyConfig? {
        val host = hostState.text.toString().trim()
        val port = portState.text.toString().trim().toIntOrNull()
        if (host.isEmpty() || port == null || port !in 1..65535) return null
        return ProxyConfig(
            enabled = enabled,
            type = selectedType,
            host = host,
            port = port,
            username = usernameState.text.toString(),
            password = passwordState.text.toString()
        )
    }

    SettingsCard(
        title = stringResource(R.string.settings_proxy_title),
        icon = Icons.Rounded.VpnLock,
        modifier = modifier
    ) {
        Column {
            SegmentedSwitchListItem(
                title = stringResource(R.string.settings_proxy_enable),
                description = stringResource(R.string.settings_proxy_enable_desc),
                isChecked = config.enabled,
                index = 0,
                count = 1,
                isTv = isTv,
                onCheckedChange = { enable ->
                    val updated = config.copy(
                        enabled = enable,
                        type = selectedType,
                        host = hostState.text.toString().trim().ifEmpty { ProxyConfig.DEFAULT_HOST },
                        port = portState.text.toString().trim().toIntOrNull()
                            ?.takeIf { it in 1..65535 } ?: ProxyConfig.DEFAULT_PORT,
                        username = usernameState.text.toString(),
                        password = passwordState.text.toString()
                    )
                    onConfigChanged(updated)
                }
            )

            AnimatedVisibility(
                visible = config.enabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = adaptiveDp(14f))) {
                    Text(
                        text = stringResource(R.string.settings_proxy_type),
                        fontSize = adaptiveSp(13f),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = fontFamily,
                        modifier = Modifier.padding(bottom = adaptiveDp(8f))
                    )

                    val protocols = ProxyProtocol.entries
                    ExpressiveConnectedButtonGroup(
                        itemsCount = protocols.size,
                        selectedIndex = protocols.indexOf(selectedType).coerceAtLeast(0),
                        onSelect = { index ->
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            selectedType = protocols[index]
                            testResult = null
                        }
                    ) { index, isSelected ->
                        val label = when (protocols[index]) {
                            ProxyProtocol.SOCKS5 -> stringResource(R.string.settings_proxy_socks5)
                            ProxyProtocol.HTTP -> stringResource(R.string.settings_proxy_http)
                        }
                        Text(
                            text = label,
                            fontSize = adaptiveSp(12f),
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                    }

                    if (selectedType == ProxyProtocol.SOCKS5) {
                        Spacer(modifier = Modifier.height(adaptiveDp(6f)))
                        Text(
                            text = stringResource(R.string.settings_proxy_socks5_dns_note),
                            fontSize = adaptiveSp(11f),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            fontFamily = fontFamily
                        )
                    }

                    Spacer(modifier = Modifier.height(adaptiveDp(12f)))

                    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                        ProxySegmentedInputField(
                            state = hostState,
                            label = stringResource(R.string.settings_proxy_host),
                            placeholder = ProxyConfig.DEFAULT_HOST,
                            icon = Icons.Rounded.Dns,
                            index = 0,
                            count = 2,
                            isTv = isTv,
                            keyboardType = KeyboardType.Uri
                        )
                        ProxySegmentedInputField(
                            state = portState,
                            label = stringResource(R.string.settings_proxy_port),
                            placeholder = ProxyConfig.DEFAULT_PORT.toString(),
                            icon = Icons.Rounded.Lan,
                            index = 1,
                            count = 2,
                            isTv = isTv,
                            keyboardType = KeyboardType.Number
                        )
                    }

                    Spacer(modifier = Modifier.height(adaptiveDp(10f)))

                    SegmentedSwitchListItem(
                        title = stringResource(R.string.settings_proxy_auth_toggle),
                        isChecked = showAuth,
                        index = 0,
                        count = 1,
                        isTv = isTv,
                        onCheckedChange = { showAuth = it }
                    )

                    AnimatedVisibility(
                        visible = showAuth,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = adaptiveDp(8f)),
                            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                        ) {
                            ProxySegmentedInputField(
                                state = usernameState,
                                label = stringResource(R.string.settings_proxy_username),
                                placeholder = "",
                                icon = Icons.Rounded.Person,
                                index = 0,
                                count = 2,
                                isTv = isTv,
                                keyboardType = KeyboardType.Text
                            )
                            ProxySegmentedInputField(
                                state = passwordState,
                                label = stringResource(R.string.settings_proxy_password),
                                placeholder = "",
                                icon = Icons.Rounded.Key,
                                index = 1,
                                count = 2,
                                isTv = isTv,
                                isPassword = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(adaptiveDp(14f)))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(adaptiveDp(8f))
                    ) {
                        (val saveInteraction = interactionSource, val isSaveFocused = isFocused, val saveScale = scale, val saveBorderW = borderWidth, val saveBorderC = borderColor) = rememberTvFocusState(
                            isTv = isTv,
                            focusedScale = 1.03f,
                            focusedBorderWidth = 2.dp,
                            unfocusedBorderWidth = 0.dp,
                            focusedBorderColor = MaterialTheme.colorScheme.inversePrimary,
                            unfocusedBorderColor = Color.Transparent
                        )
                        Button(
                            onClick = {
                                val draft = buildDraftConfig(enabled = true)
                                if (draft == null) {
                                    HapticUtils.vibrate(context, HapticType.ERROR)
                                    Toast.makeText(
                                        context,
                                        resources.getString(R.string.settings_proxy_invalid),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    HapticUtils.vibrate(context, HapticType.SUCCESS)
                                    onConfigChanged(draft)
                                    Toast.makeText(
                                        context,
                                        resources.getString(R.string.settings_proxy_saved),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            interactionSource = saveInteraction,
                            border = if (isSaveFocused) BorderStroke(saveBorderW, saveBorderC) else null,
                            contentPadding = PaddingValues(horizontal = adaptiveDp(12f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(adaptiveDp(44f))
                                .zIndex(if (isSaveFocused) 2f else 0f)
                                .graphicsLayer {
                                    scaleX = saveScale
                                    scaleY = saveScale
                                }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                            Text(
                                text = stringResource(R.string.settings_proxy_save),
                                fontSize = adaptiveSp(12f),
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        (val testInteraction = interactionSource, val isTestFocused = isFocused, val testScale = scale, val testBorderW = borderWidth, val testBorderC = borderColor) = rememberTvFocusState(
                            isTv = isTv,
                            focusedScale = 1.03f,
                            focusedBorderWidth = 2.dp,
                            unfocusedBorderWidth = 0.dp,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent
                        )
                        FilledTonalButton(
                            onClick = {
                                val draft = buildDraftConfig(enabled = true)
                                if (draft == null) {
                                    HapticUtils.vibrate(context, HapticType.ERROR)
                                    testResult = ProxyTestResult.InvalidConfig
                                    return@FilledTonalButton
                                }
                                HapticUtils.vibrate(context, HapticType.MEDIUM)
                                isTesting = true
                                testResult = null
                                scope.launch {
                                    val result = NetworkProxyManager.testConnection(draft)
                                    isTesting = false
                                    testResult = result
                                    HapticUtils.vibrate(
                                        context,
                                        if (result is ProxyTestResult.Success) HapticType.SUCCESS
                                        else HapticType.ERROR
                                    )
                                }
                            },
                            enabled = !isTesting,
                            interactionSource = testInteraction,
                            border = if (isTestFocused) BorderStroke(testBorderW, testBorderC) else null,
                            contentPadding = PaddingValues(horizontal = adaptiveDp(12f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(adaptiveDp(44f))
                                .zIndex(if (isTestFocused) 2f else 0f)
                                .graphicsLayer {
                                    scaleX = testScale
                                    scaleY = testScale
                                }
                        ) {
                            if (isTesting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(adaptiveDp(16f)),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.NetworkCheck,
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.IconSize)
                                )
                            }
                            Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                            Text(
                                text = stringResource(
                                    if (isTesting) R.string.settings_proxy_testing
                                    else R.string.settings_proxy_test
                                ),
                                fontSize = adaptiveSp(12f),
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    testResult?.let { result ->
                        Spacer(modifier = Modifier.height(adaptiveDp(10f)))
                        val isSuccess = result is ProxyTestResult.Success
                        val message = when (result) {
                            is ProxyTestResult.Success -> stringResource(
                                R.string.settings_proxy_test_success,
                                result.latencyMs.toString().toLocalizedDigits(digitType)
                            )
                            ProxyTestResult.InvalidConfig -> stringResource(
                                R.string.settings_proxy_invalid
                            )
                            is ProxyTestResult.Failure -> stringResource(
                                R.string.settings_proxy_test_failed,
                                result.message
                            )
                        }
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(adaptiveDp(14f)),
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = if (isSuccess) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = adaptiveDp(12f),
                                    vertical = adaptiveDp(10f)
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(adaptiveDp(8f))
                            ) {
                                if (isSuccess) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(adaptiveDp(16f))
                                    )
                                }
                                Text(
                                    text = message,
                                    fontSize = adaptiveSp(12f),
                                    color = if (isSuccess) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onErrorContainer
                                    },
                                    fontFamily = fontFamily
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProxySegmentedInputField(
    state: TextFieldState,
    label: String,
    placeholder: String,
    icon: ImageVector,
    index: Int,
    count: Int,
    isTv: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    val fontFamily = getFontFamilyForText()
    val focusRequester = remember { FocusRequester() }
    val itemShapes = ListItemDefaults.segmentedShapes(index = index, count = count)
    (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.02f,
        focusedBorderWidth = 2.dp,
        unfocusedBorderWidth = 0.dp,
        unfocusedBorderColor = Color.Transparent
    )
    var isInputFocused by remember { mutableStateOf(false) }

    SegmentedListItem(
        onClick = { focusRequester.requestFocus() },
        shapes = itemShapes,
        colors = ListItemDefaults.segmentedColors(
            containerColor = if (isFocused || isInputFocused) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
            overlineContentColor = if (isInputFocused) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        ),
        interactionSource = if (isTv) interactionSource else null,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isTv) {
                    Modifier
                        .zIndex(if (isFocused) 2f else 0f)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .then(
                            if (isFocused) {
                                Modifier.border(borderWidth, borderColor, itemShapes.focusedShape)
                            } else {
                                Modifier
                            }
                        )
                } else {
                    Modifier
                }
            ),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(adaptiveDp(34f))
                    .clip(CircleShape)
                    .background(
                        if (isInputFocused) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.secondaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isInputFocused) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(adaptiveDp(17f))
                )
            }
        },
        overlineContent = {
            Text(
                text = label,
                fontSize = adaptiveSp(11f),
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily
            )
        },
        content = {
            val textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = adaptiveSp(14f)
            )
            val fieldModifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { isInputFocused = it.isFocused }

            if (isPassword) {
                BasicSecureTextField(
                    state = state,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = fieldModifier
                )
            } else {
                BasicTextField(
                    state = state,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        imeAction = ImeAction.Next
                    ),
                    modifier = fieldModifier,
                    decorator = { innerTextField ->
                        if (state.text.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                style = textStyle.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                            )
                        }
                        innerTextField()
                    }
                )
            }
        }
    )
}
