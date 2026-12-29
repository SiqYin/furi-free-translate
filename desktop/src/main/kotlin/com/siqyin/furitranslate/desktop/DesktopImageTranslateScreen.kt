package com.siqyin.furitranslate.desktop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siqyin.furitranslate.core.Languages
import com.siqyin.furitranslate.core.LocalStrings
import com.siqyin.furitranslate.core.ToastKey
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import com.siqyin.furitranslate.ui.TranslateController
import com.siqyin.furitranslate.ui.TranslateUiState
import com.siqyin.furitranslate.ui.components.LanguagePickerSheet
import com.siqyin.furitranslate.ui.components.PulsingDots
import com.siqyin.furitranslate.ui.components.SectionCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.image.BufferedImage

private enum class DesktopImgPicker { INPUT, OUTPUT }

@Composable
fun DesktopImageTranslateScreen(
    state: TranslateUiState,
    controller: TranslateController,
    onHideWindow: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    var picker by remember { mutableStateOf<DesktopImgPicker?>(null) }
    var previewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var resultText by remember { mutableStateOf("") }
    var resultModel by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var lastDataUrl by remember { mutableStateOf<String?>(null) }

    fun translateLoadedImage(img: BufferedImage) {
        val scaled = DesktopPlatform.scaleImage(img, maxSide = 1600)
        previewBitmap = scaled.toComposeImageBitmap()
        resultText = ""
        resultModel = ""
        errorMsg = null
        loading = true
        val srcLang = state.inputLang
        val dstLang = state.outputLang
        scope.launch {
            val dataUrl = withContext(Dispatchers.Default) {
                DesktopPlatform.bufferedImageToDataUrl(scaled, 0.85f)
            }
            lastDataUrl = dataUrl
            val res = controller.translateImage(
                imageDataUrl = dataUrl,
                sourceLang = srcLang,
                targetLang = dstLang,
                formal = true,
            )
            loading = false
            res.fold(
                onSuccess = {
                    resultText = it.text
                    resultModel = it.model
                    controller.recordImageTranslation(
                        sourceText = strings.imageSourceLabel,
                        translatedText = it.text,
                        sourceLang = srcLang,
                        targetLang = dstLang,
                        model = it.model,
                    )
                },
                onFailure = { e ->
                    errorMsg = e.message ?: "Translation failed"
                },
            )
        }
    }

    fun retranslateLast() {
        val url = lastDataUrl ?: return
        resultText = ""
        errorMsg = null
        loading = true
        val srcLang = state.inputLang
        val dstLang = state.outputLang
        scope.launch {
            val res = controller.translateImage(url, srcLang, dstLang, formal = true)
            loading = false
            res.fold(
                onSuccess = {
                    resultText = it.text
                    resultModel = it.model
                },
                onFailure = { e ->
                    errorMsg = e.message ?: "Translation failed"
                },
            )
        }
    }

    fun pasteFromClipboard() {
        val img = DesktopPlatform.readImageFromClipboard()
        if (img != null) {
            translateLoadedImage(img)
        } else {
            controller.showToast(ToastKey.CLIPBOARD_NO_IMAGE)
        }
    }

    fun openFile() {
        scope.launch {
            val file = withContext(Dispatchers.IO) { DesktopPlatform.pickImageFile() } ?: return@launch
            val img = withContext(Dispatchers.IO) { DesktopPlatform.loadImageFile(file) }
            if (img != null) {
                translateLoadedImage(img)
            } else {
                controller.showToast(ToastKey.IMAGE_LOAD_FAILED)
            }
        }
    }

    fun captureScreen() {
        scope.launch {
            onHideWindow(true)
            delay(220)
            val img = withContext(Dispatchers.IO) { DesktopPlatform.captureFullScreen() }
            onHideWindow(false)
            if (img != null) {
                translateLoadedImage(img)
            } else {
                controller.showToast(ToastKey.IMAGE_LOAD_FAILED)
            }
        }
    }

    val isFavorite = remember(state.prefs.favorites, resultText, resultModel) {
        if (resultText.isBlank()) {
            false
        } else {
            val probe = TranslationRecord(
                id = "",
                sourceText = strings.imageSourceLabel,
                translatedText = resultText,
                sourceLang = state.inputLang,
                targetLang = state.outputLang,
                model = resultModel,
                timestamp = 0L,
            )
            state.prefs.favorites.any { it.contentMatches(probe) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyDown && ev.key == Key.V && (ev.isCtrlPressed || ev.isMetaPressed)) {
                    pasteFromClipboard()
                    true
                } else {
                    false
                }
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                Spacer(Modifier.width(6.dp))
                Text(strings.imageTranslateTitle, style = MaterialTheme.typography.titleLarge)
            }

            // Language pair selector bar
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val srcLabel = if (state.inputLang == Languages.AUTO) {
                        strings.autoDetect
                    } else {
                        Languages.byCode(state.inputLang)?.nativeName ?: state.inputLang
                    }
                    val dstLabel = Languages.byCode(state.outputLang)?.nativeName ?: state.outputLang
                    TextButton(onClick = { picker = DesktopImgPicker.INPUT }, modifier = Modifier.weight(1f)) {
                        Text(srcLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(
                        Icons.Rounded.SwapHoriz,
                        contentDescription = strings.swapLanguages,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable {
                                controller.onSwapLanguages()
                            }
                            .padding(8.dp),
                    )
                    TextButton(onClick = { picker = DesktopImgPicker.OUTPUT }, modifier = Modifier.weight(1f)) {
                        Text(dstLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Source buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(onClick = ::openFile, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.chooseImageFile, maxLines = 1)
                }
                OutlinedButton(onClick = ::pasteFromClipboard, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.pasteImage, maxLines = 1)
                }
                OutlinedButton(onClick = ::captureScreen, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.ScreenshotMonitor, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.captureScreen, maxLines = 1)
                }
            }

            // Preview area
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 380.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            ) {
                val bmp = previewBitmap
                if (bmp == null) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            strings.imageDropHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                    )
                }
            }

            // Result card
            if (loading || resultText.isNotBlank() || errorMsg != null) {
                SectionCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (resultModel.isNotBlank()) {
                                    strings.visionDirectBadge(resultModel)
                                } else {
                                    strings.imageTranslation
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.weight(1f))
                            if (loading) PulsingDots()
                        }

                        when {
                            loading -> Text(
                                strings.analyzingImage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            resultText.isNotBlank() -> {
                                Text(resultText, style = MaterialTheme.typography.bodyLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(resultText))
                                            controller.showToast(ToastKey.COPIED)
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.copy)
                                    }
                                    OutlinedButton(onClick = {
                                        controller.toggleImageFavorite(
                                            sourceText = strings.imageSourceLabel,
                                            translatedText = resultText,
                                            sourceLang = state.inputLang,
                                            targetLang = state.outputLang,
                                            model = resultModel,
                                        )
                                    }) {
                                        Icon(
                                            if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = if (isFavorite) strings.unfavorite else strings.favorite,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    OutlinedButton(onClick = {
                                        controller.applyImageResultToHome(
                                            sourceText = strings.imageSourceLabel,
                                            translatedText = resultText,
                                            sourceLang = state.inputLang,
                                            targetLang = state.outputLang,
                                            model = resultModel,
                                        )
                                        onBack()
                                    }) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = strings.applyToHome, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            errorMsg != null -> {
                                Text(
                                    errorMsg.orEmpty(),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                TextButton(onClick = ::retranslateLast) {
                                    Text(strings.retry)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    when (picker) {
        DesktopImgPicker.INPUT -> LanguagePickerSheet(
            title = strings.chooseInputLanguage,
            selectedCode = state.inputLang,
            includeAuto = true,
            autoLabel = strings.autoDetect,
            onSelect = {
                controller.onSelectInputLanguage(it)
                if (lastDataUrl != null) retranslateLast()
            },
            onDismiss = { picker = null },
        )
        DesktopImgPicker.OUTPUT -> LanguagePickerSheet(
            title = strings.chooseOutputLanguage,
            selectedCode = state.outputLang,
            includeAuto = false,
            autoLabel = strings.autoDetect,
            onSelect = {
                controller.onSelectOutputLanguage(it)
                if (lastDataUrl != null) retranslateLast()
            },
            onDismiss = { picker = null },
        )
        null -> Unit
    }
}
