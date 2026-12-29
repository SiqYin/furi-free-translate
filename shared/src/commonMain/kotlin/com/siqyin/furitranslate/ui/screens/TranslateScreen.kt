package com.siqyin.furitranslate.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siqyin.furitranslate.core.Languages
import com.siqyin.furitranslate.core.LocalStrings
import com.siqyin.furitranslate.core.ToastKey
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import com.siqyin.furitranslate.data.translate.TranslateException
import com.siqyin.furitranslate.platform.platformImePadding
import com.siqyin.furitranslate.platform.platformNavigationBarsPadding
import com.siqyin.furitranslate.platform.platformStatusBarsPadding
import com.siqyin.furitranslate.ui.TranslateController
import com.siqyin.furitranslate.ui.TranslateUiState
import com.siqyin.furitranslate.ui.components.LanguagePickerSheet
import com.siqyin.furitranslate.ui.components.PulsingDots
import com.siqyin.furitranslate.ui.components.pressScale
import com.siqyin.furitranslate.ui.components.translateErrorText
import com.siqyin.furitranslate.ui.theme.TranslateInputTextStyle
import com.siqyin.furitranslate.ui.theme.TranslateOutputTextStyle

private enum class PickerTarget { INPUT, OUTPUT }

@Composable
fun TranslateScreen(
    state: TranslateUiState,
    controller: TranslateController,
    onOpenFavorites: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCamera: () -> Unit,
) {
    val strings = LocalStrings.current
    var pickerTarget by remember { mutableStateOf<PickerTarget?>(null) }
    val inputLabel = if (state.inputLang == Languages.AUTO) {
        strings.autoDetect
    } else {
        Languages.byCode(state.inputLang)?.nativeName ?: state.inputLang
    }
    val outputLabel = Languages.byCode(state.outputLang)?.nativeName ?: state.outputLang

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .platformStatusBarsPadding()
                .platformImePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallCircleButton(
                    icon = Icons.Outlined.BookmarkBorder,
                    contentDescription = strings.favorites,
                    onClick = onOpenFavorites,
                )
                Spacer(Modifier.width(8.dp))
                SmallCircleButton(
                    icon = Icons.Outlined.History,
                    contentDescription = strings.history,
                    onClick = onOpenHistory,
                )
                Spacer(Modifier.weight(1f))
                SmallCircleButton(
                    icon = Icons.Outlined.Settings,
                    contentDescription = strings.settings,
                    onClick = onOpenSettings,
                )
            }

            InputCard(
                state = state,
                inputLabel = inputLabel,
                outputLabel = outputLabel,
                onInputChange = controller::onInputChange,
                onFormalTranslate = controller::onFormalTranslate,
                onSwap = controller::onSwapLanguages,
                onPickInput = { pickerTarget = PickerTarget.INPUT },
                onPickOutput = { pickerTarget = PickerTarget.OUTPUT },
            )

            Spacer(Modifier.height(14.dp))

            ActionButtonsRow(
                onPlaceholderClick = { controller.showToast(ToastKey.COMING_SOON) },
                onCameraClick = onOpenCamera,
            )

            AnimatedVisibility(
                visible = state.inputText.isNotBlank(),
                enter = fadeIn(tween(200)) + expandVertically(spring(dampingRatio = 0.82f, stiffness = 360f), expandFrom = Alignment.Top),
                exit = fadeOut(tween(140)) + shrinkVertically(tween(180), shrinkTowards = Alignment.Top),
            ) {
                Column {
                    SmallDivider()
                    OutputCard(state = state, controller = controller)
                }
            }

            Spacer(Modifier.height(20.dp))
            Spacer(Modifier.platformNavigationBarsPadding())
        }
    }

    when (pickerTarget) {
        PickerTarget.INPUT -> LanguagePickerSheet(
            title = strings.chooseInputLanguage,
            selectedCode = state.inputLang,
            includeAuto = true,
            autoLabel = strings.autoDetect,
            onSelect = controller::onSelectInputLanguage,
            onDismiss = { pickerTarget = null },
        )
        PickerTarget.OUTPUT -> LanguagePickerSheet(
            title = strings.chooseOutputLanguage,
            selectedCode = state.outputLang,
            includeAuto = false,
            autoLabel = strings.autoDetect,
            onSelect = controller::onSelectOutputLanguage,
            onDismiss = { pickerTarget = null },
        )
        null -> Unit
    }
}

@Composable
private fun SmallCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(40.dp)
            .pressScale(interaction)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
private fun InputCard(
    state: TranslateUiState,
    inputLabel: String,
    outputLabel: String,
    onInputChange: (String) -> Unit,
    onFormalTranslate: () -> Unit,
    onSwap: () -> Unit,
    onPickInput: () -> Unit,
    onPickOutput: () -> Unit,
) {
    val strings = LocalStrings.current
    var swapRotation by remember { mutableFloatStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = swapRotation,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 280f),
        label = "swapRotation",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp)
        ) {
            BasicTextField(
                value = state.inputText,
                onValueChange = onInputChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 148.dp, max = 260.dp)
                    .onPreviewKeyEvent { event ->
                        val isEnter = event.key == Key.Enter || event.key == Key.NumPadEnter
                        if (isEnter && event.type == KeyEventType.KeyDown && !event.isShiftPressed) {
                            onFormalTranslate()
                            true
                        } else {
                            false
                        }
                    },
                textStyle = TranslateInputTextStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onFormalTranslate() }),
                decorationBox = { innerTextField ->
                    Box {
                        if (state.inputText.isEmpty()) {
                            Text(
                                text = strings.inputHint,
                                style = TranslateInputTextStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
                            )
                        }
                        innerTextField()
                    }
                },
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LanguageButton(
                    label = inputLabel,
                    onClick = onPickInput,
                    modifier = Modifier.weight(1f),
                )
                val swapInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .pressScale(swapInteraction)
                        .graphicsLayer { rotationZ = animatedRotation }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable(
                            interactionSource = swapInteraction,
                            indication = LocalIndication.current,
                        ) {
                            swapRotation += 180f
                            onSwap()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = strings.swapLanguages,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                LanguageButton(
                    label = outputLabel,
                    onClick = onPickOutput,
                    modifier = Modifier.weight(1f),
                    alignEnd = true,
                )
            }
        }
    }
}

@Composable
private fun LanguageButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .pressScale(interaction)
            .clip(RoundedCornerShape(50))
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 2 }) togetherWith
                    (fadeOut(tween(120)) + slideOutVertically(tween(140)) { -it / 2 })
            },
            label = "languageLabel",
        ) { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ActionButtonsRow(
    onPlaceholderClick: () -> Unit,
    onCameraClick: () -> Unit,
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val translateInteraction = remember { MutableInteractionSource() }
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .pressScale(translateInteraction),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = translateInteraction,
                        indication = LocalIndication.current,
                        onClick = onPlaceholderClick,
                    )
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(21.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.translateNow,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        RoundActionButton(
            icon = Icons.Rounded.Mic,
            contentDescription = strings.voiceInput,
            onClick = onPlaceholderClick,
        )
        RoundActionButton(
            icon = Icons.Rounded.PhotoCamera,
            contentDescription = strings.cameraTranslate,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
            onClick = onCameraClick,
        )
    }
}

@Composable
private fun RoundActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(56.dp)
            .pressScale(interaction)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun SmallDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        val width by animateDpAsState(
            targetValue = 48.dp,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 380f),
            label = "dividerWidth",
        )
        Box(
            modifier = Modifier
                .width(width)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}

@Composable
private fun OutputCard(
    state: TranslateUiState,
    controller: TranslateController,
) {
    val strings = LocalStrings.current
    val trimmedInput = state.inputText.trim()
    val formalValid = state.formal.matches(trimmedInput, state.inputLang, state.outputLang)
    val formalLoading = state.formal.loading &&
        state.formal.sourceText == trimmedInput &&
        state.formal.sourceLang == state.inputLang &&
        state.formal.targetLang == state.outputLang
    val liveLoading = state.live.loading
    val loading = formalLoading || (!formalValid && liveLoading)

    val displayText = when {
        formalValid -> state.formal.text
        state.live.text.isNotEmpty() -> state.live.text
        else -> ""
    }
    val model = if (formalValid) state.formal.model else state.live.model
    val detected = if (formalValid) state.formal.detected else state.live.detected
    val error: TranslateException? = when {
        formalValid -> null
        state.live.error != null && state.live.text.isEmpty() -> state.live.error
        state.formal.error != null -> state.formal.error
        state.live.error != null -> state.live.error
        else -> null
    }
    val formalError = state.formal.error

    val isFavorite = remember(state.prefs.favorites, formalValid, state.formal) {
        if (!formalValid) {
            false
        } else {
            val probe = TranslationRecord(
                id = "",
                sourceText = state.formal.sourceText,
                translatedText = state.formal.text,
                sourceLang = state.formal.sourceLang,
                targetLang = state.formal.targetLang,
                model = state.formal.model,
                timestamp = 0L,
            )
            state.prefs.favorites.any { it.contentMatches(probe) }
        }
    }

    val textAlpha by animateFloatAsState(
        targetValue = if (loading) 0.55f else 1f,
        animationSpec = tween(220),
        label = "outputAlpha",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)),
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val chipColor by animateColorAsState(
                    targetValue = if (formalValid) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    label = "modelChip",
                )
                val chipContent by animateColorAsState(
                    targetValue = if (formalValid) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                    label = "modelChipContent",
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = chipColor,
                    contentColor = chipContent,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (formalValid) Icons.Rounded.AutoAwesome else Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        val label = when {
                            formalValid -> strings.badgeFormal(model)
                            model.isNotEmpty() -> strings.badgeLive(model)
                            else -> strings.translating
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (loading) {
                    Spacer(Modifier.width(10.dp))
                    PulsingDots()
                }
                Spacer(Modifier.weight(1f))
                if (state.inputLang == Languages.AUTO && detected != null) {
                    Text(
                        text = strings.detectedLanguage(detected.nativeName),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 8.dp, end = 4.dp)
                    .heightIn(min = 58.dp),
            ) {
                when {
                    displayText.isNotEmpty() -> {
                        Crossfade(
                            targetState = displayText,
                            animationSpec = tween(260),
                            label = "outputText",
                        ) { text ->
                            Text(
                                text = text,
                                style = TranslateOutputTextStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.graphicsLayer { alpha = textAlpha },
                            )
                        }
                    }
                    loading -> PulsingDots(modifier = Modifier.padding(top = 8.dp))
                    error != null -> Column {
                        Text(
                            text = translateErrorText(error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = { controller.retryTranslation() }) {
                            Text(strings.retry)
                        }
                    }
                }
            }

            if (displayText.isNotEmpty() && !formalValid && formalError != null) {
                Text(
                    text = translateErrorText(formalError),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!formalValid && !formalLoading && displayText.isNotEmpty()) {
                    Text(
                        text = strings.pressEnterHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (displayText.isNotEmpty()) {
                    val clipboard = LocalClipboardManager.current
                    SmallIconAction(
                        icon = Icons.Rounded.ContentCopy,
                        contentDescription = strings.copy,
                        onClick = {
                            clipboard.setText(AnnotatedString(displayText))
                            controller.showToast(ToastKey.COPIED)
                        },
                    )
                }
                AnimatedVisibility(
                    visible = formalValid,
                    enter = scaleIn(spring(dampingRatio = 0.55f, stiffness = 500f), initialScale = 0.6f) + fadeIn(tween(160)),
                    exit = scaleOut(targetScale = 0.6f) + fadeOut(tween(120)),
                ) {
                    SmallIconAction(
                        icon = if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isFavorite) strings.unfavorite else strings.favorite,
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = controller::toggleFavorite,
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallIconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(42.dp)
            .pressScale(interaction, pressedScale = 0.86f)
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp),
        )
    }
}
