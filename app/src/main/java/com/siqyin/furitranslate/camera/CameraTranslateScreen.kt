package com.siqyin.furitranslate.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.siqyin.furitranslate.core.Languages
import com.siqyin.furitranslate.core.LocalStrings
import com.siqyin.furitranslate.core.ToastKey
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import com.siqyin.furitranslate.ui.TranslateController
import com.siqyin.furitranslate.ui.TranslateUiState
import com.siqyin.furitranslate.ui.components.LanguagePickerSheet
import com.siqyin.furitranslate.ui.components.PulsingDots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.math.roundToInt

private enum class CameraMode { LIVE_OVERLAY, VISION_DIRECT }
private enum class CameraPicker { INPUT, OUTPUT }

private data class DetectedBlock(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val text: String,
)

private data class TranslatedOverlayBlock(
    val box: DetectedBlock,
    val translated: String,
)

private data class CapturedImageState(
    val bitmap: Bitmap,
    val dataUrl: String,
    val blocks: List<TranslatedOverlayBlock> = emptyList(),
    val extractedSource: String = "",
    val formalTranslation: String = "",
    val model: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val showOverlay: Boolean = true,
)

@Composable
fun CameraTranslateScreen(
    state: TranslateUiState,
    controller: TranslateController,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val strings = LocalStrings.current
    val clipboard = LocalClipboardManager.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        permissionRequested = true
    }

    LaunchedEffect(Unit) {
        if (!hasPermission && !permissionRequested) {
            permissionRequested = true
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var cameraMode by remember { mutableStateOf(CameraMode.LIVE_OVERLAY) }
    var isPaused by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }
    var pickerTarget by remember { mutableStateOf<CameraPicker?>(null) }
    var selectedBlock by remember { mutableStateOf<TranslatedOverlayBlock?>(null) }

    // Live overlay state
    var liveBlocks by remember { mutableStateOf<List<TranslatedOverlayBlock>>(emptyList()) }
    var liveFrameWidth by remember { mutableIntStateOf(1) }
    var liveFrameHeight by remember { mutableIntStateOf(1) }
    var liveSignature by remember { mutableStateOf("") }
    var liveTranslating by remember { mutableStateOf(false) }
    var liveVisionText by remember { mutableStateOf("") }
    var liveVisionModel by remember { mutableStateOf("") }
    var liveVisionActive by remember { mutableStateOf(false) }
    var lastLiveCallMs by remember { mutableLongStateOf(0L) }
    val liveInFlight = remember { AtomicBoolean(false) }

    // Captured / picked image state
    var captured by remember { mutableStateOf<CapturedImageState?>(null) }

    // CameraX refs
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }

    // Script-aware ML Kit recognizer
    val scriptKey = TextOverlayHelper.recognizerScriptFor(state.inputLang)
    val recognizer = remember(scriptKey) { createRecognizer(scriptKey) }
    DisposableEffect(recognizer) {
        onDispose { runCatching { recognizer.close() } }
    }
    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    fun analyzeCapturedBitmap(bmp: Bitmap) {
        val scaled = scaleBitmap(bmp, maxSide = 1600)
        val dataUrl = bitmapToDataUrl(scaled, quality = 85)
        captured = CapturedImageState(bitmap = scaled, dataUrl = dataUrl, loading = true)
        val srcLang = state.inputLang
        val dstLang = state.outputLang

        scope.launch {
            // 1. Run on-device ML Kit OCR to extract text blocks & coordinates
            val ocrBlocks = runMlKit(recognizer, scaled)
            val sourceJoined = ocrBlocks.joinToString("\n") { it.text }.trim()

            // Update source text immediately while network calls run
            captured = captured?.copy(extractedSource = sourceJoined)

            // 2. Run native Index-Translate 35B multimodal vision translation (aligned with call_api.py)
            var formalText = ""
            var formalModel = ""
            var errMsg: String? = null
            val visionResult = controller.translateImage(
                imageDataUrl = dataUrl,
                sourceLang = srcLang,
                targetLang = dstLang,
                formal = true,
            )
            visionResult.fold(
                onSuccess = { res ->
                    formalText = res.text
                    formalModel = res.model
                },
                onFailure = { e ->
                    errMsg = e.message ?: "Translation failed"
                },
            )

            // 3. If OCR found blocks, also batch-translate them for exact in-place overlay rendering
            val overlayBlocks = if (ocrBlocks.isNotEmpty()) {
                val batchRes = controller.translateBlocks(
                    blocks = ocrBlocks.map { it.text },
                    sourceLang = srcLang,
                    targetLang = dstLang,
                    formal = true,
                )
                val map = batchRes.getOrNull()?.translations.orEmpty()
                if (formalText.isBlank() && map.isNotEmpty()) {
                    formalText = ocrBlocks.indices.mapNotNull { map[it] }.joinToString("\n")
                    formalModel = batchRes.getOrNull()?.model.orEmpty()
                    errMsg = null
                }
                ocrBlocks.mapIndexedNotNull { idx, b ->
                    val t = map[idx]?.trim().orEmpty()
                    if (t.isEmpty()) null else TranslatedOverlayBlock(b, t)
                }
            } else {
                emptyList()
            }

            captured = captured?.copy(
                blocks = overlayBlocks,
                extractedSource = sourceJoined,
                formalTranslation = formalText,
                model = formalModel,
                loading = false,
                error = if (formalText.isBlank()) errMsg else null,
            )

            if (formalText.isNotBlank()) {
                controller.recordImageTranslation(
                    sourceText = sourceJoined.ifEmpty { strings.imageSourceLabel },
                    translatedText = formalText,
                    sourceLang = srcLang,
                    targetLang = dstLang,
                    model = formalModel,
                )
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) { loadOrientedBitmapFromUri(context, uri) }
                if (bmp != null) {
                    analyzeCapturedBitmap(bmp)
                } else {
                    controller.showToast(ToastKey.IMAGE_LOAD_FAILED)
                }
            }
        }
    }

    // Reset live cache when languages change
    LaunchedEffect(state.inputLang, state.outputLang, cameraMode) {
        liveSignature = ""
        liveBlocks = emptyList()
        liveVisionText = ""
        liveVisionActive = false
        lastLiveCallMs = 0L
    }

    // Toggle torch safely
    LaunchedEffect(torchOn, cameraRef) {
        runCatching { cameraRef?.cameraControl?.enableTorch(torchOn) }
    }

    fun triggerCapture() {
        val ic = imageCaptureRef ?: return
        ic.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val bmp = runCatching { imageProxyToBitmap(image) }.getOrNull()
                    image.close()
                    if (bmp != null) {
                        scope.launch(Dispatchers.Main) { analyzeCapturedBitmap(bmp) }
                    } else {
                        scope.launch(Dispatchers.Main) { controller.showToast(ToastKey.IMAGE_LOAD_FAILED) }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    scope.launch(Dispatchers.Main) { controller.showToast(ToastKey.IMAGE_LOAD_FAILED) }
                }
            },
        )
    }

    fun processAnalysisFrame(imageProxy: ImageProxy) {
        if (isPaused || captured != null) {
            imageProxy.close()
            return
        }
        val now = System.currentTimeMillis()
        val (uW, uH) = TextOverlayHelper.uprightSize(
            imageProxy.width,
            imageProxy.height,
            imageProxy.imageInfo.rotationDegrees,
        )

        if (cameraMode == CameraMode.VISION_DIRECT) {
            if (now - lastLiveCallMs < 2000L || !liveInFlight.compareAndSet(false, true)) {
                imageProxy.close()
                return
            }
            val bmp = runCatching { imageProxyToBitmap(imageProxy) }.getOrNull()
            imageProxy.close()
            if (bmp == null) {
                liveInFlight.set(false)
                return
            }
            lastLiveCallMs = now
            scope.launch {
                try {
                    liveTranslating = true
                    liveVisionActive = true
                    val small = withContext(Dispatchers.Default) { scaleBitmap(bmp, maxSide = 960) }
                    val url = withContext(Dispatchers.Default) { bitmapToDataUrl(small, quality = 72) }
                    val res = controller.translateImage(
                        imageDataUrl = url,
                        sourceLang = state.inputLang,
                        targetLang = state.outputLang,
                        formal = false,
                    )
                    res.onSuccess {
                        liveVisionText = it.text
                        liveVisionModel = it.model
                        liveBlocks = emptyList()
                    }
                } finally {
                    liveTranslating = false
                    liveInFlight.set(false)
                }
            }
            return
        }

        // Live AR overlay mode: run ML Kit first
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }
        val rotation = imageProxy.imageInfo.rotationDegrees
        val inputImage = InputImage.fromMediaImage(mediaImage, rotation)
        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val detected = visionText.textBlocks
                    .mapNotNull { blk ->
                        val box = blk.boundingBox ?: return@mapNotNull null
                        val txt = blk.text.trim()
                        if (txt.isEmpty()) null else DetectedBlock(
                            left = box.left.toFloat(),
                            top = box.top.toFloat(),
                            right = box.right.toFloat(),
                            bottom = box.bottom.toFloat(),
                            text = txt,
                        )
                    }
                    .take(18)

                if (detected.isEmpty()) {
                    // Fallback to Index-Translate native Vision on scripts ML Kit doesn't cover (Arabic/Russian/Thai/etc.)
                    val currentNow = System.currentTimeMillis()
                    if (currentNow - lastLiveCallMs >= 2600L && liveInFlight.compareAndSet(false, true)) {
                        val bmp = runCatching { imageProxyToBitmap(imageProxy) }.getOrNull()
                        if (bmp != null) {
                            lastLiveCallMs = currentNow
                            scope.launch {
                                try {
                                    liveTranslating = true
                                    liveVisionActive = true
                                    val small = withContext(Dispatchers.Default) { scaleBitmap(bmp, maxSide = 896) }
                                    val url = withContext(Dispatchers.Default) { bitmapToDataUrl(small, quality = 70) }
                                    val res = controller.translateImage(
                                        imageDataUrl = url,
                                        sourceLang = state.inputLang,
                                        targetLang = state.outputLang,
                                        formal = false,
                                    )
                                    res.onSuccess {
                                        liveVisionText = it.text
                                        liveVisionModel = it.model
                                        liveBlocks = emptyList()
                                    }
                                } finally {
                                    liveTranslating = false
                                    liveInFlight.set(false)
                                }
                            }
                        } else {
                            liveInFlight.set(false)
                        }
                    }
                    return@addOnSuccessListener
                }

                val sig = TextOverlayHelper.blocksSignature(detected.map { it.text })
                liveFrameWidth = uW
                liveFrameHeight = uH
                liveVisionActive = false

                // If unchanged, just refresh positions smoothly without hitting the API again
                if (sig == liveSignature && liveBlocks.isNotEmpty()) {
                    if (liveBlocks.size == detected.size) {
                        liveBlocks = detected.mapIndexed { idx, box ->
                            TranslatedOverlayBlock(box, liveBlocks[idx].translated)
                        }
                    }
                    return@addOnSuccessListener
                }

                val currentNow = System.currentTimeMillis()
                if (currentNow - lastLiveCallMs < 900L || !liveInFlight.compareAndSet(false, true)) {
                    return@addOnSuccessListener
                }
                lastLiveCallMs = currentNow
                scope.launch {
                    try {
                        liveTranslating = true
                        val res = controller.translateBlocks(
                            blocks = detected.map { it.text },
                            sourceLang = state.inputLang,
                            targetLang = state.outputLang,
                            formal = false,
                        )
                        res.onSuccess { br ->
                            val translated = detected.mapIndexedNotNull { idx, b ->
                                val t = br.translations[idx]?.trim().orEmpty()
                                if (t.isEmpty()) null else TranslatedOverlayBlock(b, t)
                            }
                            if (translated.isNotEmpty()) {
                                liveSignature = sig
                                liveBlocks = translated
                                liveVisionText = ""
                            }
                        }
                    } finally {
                        liveTranslating = false
                        liveInFlight.set(false)
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val currentCaptured = captured
        if (currentCaptured != null) {
            CapturedResultView(
                state = state,
                captured = currentCaptured,
                controller = controller,
                onToggleOverlay = {
                    captured = currentCaptured.copy(showOverlay = !currentCaptured.showOverlay)
                },
                onRetake = { captured = null },
                onBack = onBack,
                onBlockClick = { selectedBlock = it },
                onCopy = { text ->
                    clipboard.setText(AnnotatedString(text))
                    controller.showToast(ToastKey.COPIED)
                },
            )
        } else if (!hasPermission) {
            CameraPermissionFallback(
                onGrant = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                onPickGallery = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onBack = onBack,
            )
        } else {
            // Live CameraX preview + AR overlay
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val viewWidthPx = constraints.maxWidth.toFloat()
                val viewHeightPx = constraints.maxHeight.toFloat()
                val density = LocalDensity.current.density

                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        }
                        val future = ProcessCameraProvider.getInstance(ctx)
                        future.addListener({
                            val provider = future.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val imageCapture = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build()
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also {
                                    it.setAnalyzer(cameraExecutor) { proxy ->
                                        processAnalysisFrame(proxy)
                                    }
                                }
                            runCatching {
                                provider.unbindAll()
                                val cam = provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageCapture,
                                    analysis,
                                )
                                cameraRef = cam
                                imageCaptureRef = imageCapture
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize(),
                )

                // Floating AR translated blocks (Google Translate style)
                if (cameraMode == CameraMode.LIVE_OVERLAY && !liveVisionActive) {
                    liveBlocks.forEach { item ->
                        val mapped = TextOverlayHelper.mapRectFillCenter(
                            rectLeft = item.box.left,
                            rectTop = item.box.top,
                            rectRight = item.box.right,
                            rectBottom = item.box.bottom,
                            uprightImageWidth = liveFrameWidth.toFloat(),
                            uprightImageHeight = liveFrameHeight.toFloat(),
                            viewWidth = viewWidthPx,
                            viewHeight = viewHeightPx,
                        )
                        if (mapped.width > 12f && mapped.height > 10f) {
                            val fontSizeSp = TextOverlayHelper.estimateFontSizeSp(
                                mapped.height,
                                density,
                                item.translated.length,
                            )
                            Surface(
                                modifier = Modifier
                                    .offset { IntOffset(mapped.left.roundToInt(), mapped.top.roundToInt()) }
                                    .heightIn(min = (mapped.height / density).dp.coerceAtLeast(22.dp))
                                    .clickable { selectedBlock = item },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xD9FFFFFF),
                                shadowElevation = 4.dp,
                            ) {
                                Text(
                                    text = item.translated,
                                    color = Color(0xFF12161C),
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.2f).sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Floating Vision-direct card (used when Vision mode is selected or ML Kit sees unsupported script)
                AnimatedVisibility(
                    visible = (cameraMode == CameraMode.VISION_DIRECT || liveVisionActive) &&
                        (liveVisionText.isNotBlank() || liveTranslating),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 140.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xCC10141A),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = liveVisionText.isNotBlank()) {
                                clipboard.setText(AnnotatedString(liveVisionText))
                                controller.showToast(ToastKey.COPIED)
                            },
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFA6C8F5),
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (liveVisionModel.isNotBlank()) {
                                        strings.visionDirectBadge(liveVisionModel)
                                    } else {
                                        strings.liveFallbackVisionHint
                                    },
                                    color = Color(0xFFA6C8F5),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                Spacer(Modifier.weight(1f))
                                if (liveTranslating) {
                                    PulsingDots(color = Color(0xFFA6C8F5))
                                }
                            }
                            if (liveVisionText.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = liveVisionText,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 8,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Top floating controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OverlayCircleButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back,
                            onClick = onBack,
                        )
                        Spacer(Modifier.width(8.dp))
                        // Compact language pair bar
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            color = Color(0xB312161C),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val srcLabel = if (state.inputLang == Languages.AUTO) {
                                    strings.autoDetect
                                } else {
                                    Languages.byCode(state.inputLang)?.nativeName ?: state.inputLang
                                }
                                val dstLabel = Languages.byCode(state.outputLang)?.nativeName ?: state.outputLang
                                TextButton(
                                    onClick = { pickerTarget = CameraPicker.INPUT },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        srcLabel,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = strings.swapLanguages,
                                    tint = Color(0xFFA6C8F5),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable { controller.onSwapLanguages() }
                                        .padding(6.dp),
                                )
                                TextButton(
                                    onClick = { pickerTarget = CameraPicker.OUTPUT },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        dstLabel,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        OverlayCircleButton(
                            icon = if (torchOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                            contentDescription = strings.toggleFlash,
                            onClick = { torchOn = !torchOn },
                        )
                    }

                    // Mode toggle chips
                    Row(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CameraModeChip(
                            label = strings.modeLiveOverlay,
                            selected = cameraMode == CameraMode.LIVE_OVERLAY,
                            onClick = { cameraMode = CameraMode.LIVE_OVERLAY },
                        )
                        CameraModeChip(
                            label = strings.modeVisionDirect,
                            selected = cameraMode == CameraMode.VISION_DIRECT,
                            onClick = { cameraMode = CameraMode.VISION_DIRECT },
                        )
                    }
                }

                // Bottom shutter bar
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OverlayCircleButton(
                        icon = Icons.Rounded.PhotoLibrary,
                        contentDescription = strings.pickFromGallery,
                        size = 54,
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    )
                    // Shutter button
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { triggerCapture() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = strings.captureTranslate,
                            tint = Color(0xFF2D5F8B),
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    OverlayCircleButton(
                        icon = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (isPaused) strings.resumePreview else strings.pausePreview,
                        size = 54,
                        onClick = { isPaused = !isPaused },
                    )
                }
            }
        }
    }

    // Language pickers
    when (pickerTarget) {
        CameraPicker.INPUT -> LanguagePickerSheet(
            title = strings.chooseInputLanguage,
            selectedCode = state.inputLang,
            includeAuto = true,
            autoLabel = strings.autoDetect,
            onSelect = controller::onSelectInputLanguage,
            onDismiss = { pickerTarget = null },
        )
        CameraPicker.OUTPUT -> LanguagePickerSheet(
            title = strings.chooseOutputLanguage,
            selectedCode = state.outputLang,
            includeAuto = false,
            autoLabel = strings.autoDetect,
            onSelect = controller::onSelectOutputLanguage,
            onDismiss = { pickerTarget = null },
        )
        null -> Unit
    }

    // Clicked block detail modal
    selectedBlock?.let { blk ->
        AlertDialog(
            onDismissRequest = { selectedBlock = null },
            title = { Text(strings.blockDetailTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(blk.box.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(blk.translated, style = MaterialTheme.typography.titleMedium)
                }
            },
            confirmButton = {
                FilledTonalButton(onClick = {
                    clipboard.setText(AnnotatedString(blk.translated))
                    controller.showToast(ToastKey.COPIED)
                    selectedBlock = null
                }) {
                    Text(strings.copy)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBlock = null }) {
                    Text(strings.close)
                }
            },
        )
    }
}

@Composable
private fun CapturedResultView(
    state: TranslateUiState,
    captured: CapturedImageState,
    controller: TranslateController,
    onToggleOverlay: () -> Unit,
    onRetake: () -> Unit,
    onBack: () -> Unit,
    onBlockClick: (TranslatedOverlayBlock) -> Unit,
    onCopy: (String) -> Unit,
) {
    val strings = LocalStrings.current
    val density = LocalDensity.current.density
    val sourceDisplay = captured.extractedSource.ifEmpty { strings.imageSourceLabel }
    val isFavorite = remember(state.prefs.favorites, captured.formalTranslation, sourceDisplay) {
        if (captured.formalTranslation.isBlank()) {
            false
        } else {
            val probe = TranslationRecord(
                id = "",
                sourceText = sourceDisplay,
                translatedText = captured.formalTranslation,
                sourceLang = state.inputLang,
                targetLang = state.outputLang,
                model = captured.model,
                timestamp = 0L,
            )
            state.prefs.favorites.any { it.contentMatches(probe) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black),
        ) {
            val viewW = constraints.maxWidth.toFloat()
            val viewH = constraints.maxHeight.toFloat()
            Image(
                bitmap = captured.bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )

            if (captured.showOverlay && captured.blocks.isNotEmpty()) {
                captured.blocks.forEach { item ->
                    val mapped = TextOverlayHelper.mapRectFitCenter(
                        rectLeft = item.box.left,
                        rectTop = item.box.top,
                        rectRight = item.box.right,
                        rectBottom = item.box.bottom,
                        imageWidth = captured.bitmap.width.toFloat(),
                        imageHeight = captured.bitmap.height.toFloat(),
                        viewWidth = viewW,
                        viewHeight = viewH,
                    )
                    val fontSizeSp = TextOverlayHelper.estimateFontSizeSp(
                        mapped.height,
                        density,
                        item.translated.length,
                    )
                    Surface(
                        modifier = Modifier
                            .offset { IntOffset(mapped.left.roundToInt(), mapped.top.roundToInt()) }
                            .heightIn(min = (mapped.height / density).dp.coerceAtLeast(20.dp))
                            .clickable { onBlockClick(item) },
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xE6FFFFFF),
                        shadowElevation = 2.dp,
                    ) {
                        Text(
                            text = item.translated,
                            color = Color(0xFF12161C),
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.18f).sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Top bar over frozen photo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OverlayCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.back,
                    onClick = onBack,
                )
                Spacer(Modifier.weight(1f))
                if (captured.blocks.isNotEmpty()) {
                    CameraModeChip(
                        label = if (captured.showOverlay) strings.showOriginal else strings.showOverlay,
                        selected = captured.showOverlay,
                        onClick = onToggleOverlay,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                OverlayCircleButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = strings.retake,
                    onClick = onRetake,
                )
            }
        }

        // Bottom result sheet
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 3.dp,
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState()),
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
                        text = if (captured.model.isNotBlank()) {
                            strings.visionDirectBadge(captured.model)
                        } else {
                            strings.imageTranslation
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.weight(1f))
                    if (captured.loading) PulsingDots()
                }

                when {
                    captured.loading && captured.formalTranslation.isBlank() -> {
                        Text(
                            text = strings.analyzingImage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    captured.formalTranslation.isNotBlank() -> {
                        Text(
                            text = captured.formalTranslation,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (captured.extractedSource.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = strings.extractedSource,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = captured.extractedSource,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { onCopy(captured.formalTranslation) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.copy, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    controller.toggleImageFavorite(
                                        sourceText = sourceDisplay,
                                        translatedText = captured.formalTranslation,
                                        sourceLang = state.inputLang,
                                        targetLang = state.outputLang,
                                        model = captured.model,
                                    )
                                },
                            ) {
                                Icon(
                                    if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (isFavorite) strings.unfavorite else strings.favorite,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    controller.applyImageResultToHome(
                                        sourceText = sourceDisplay,
                                        translatedText = captured.formalTranslation,
                                        sourceLang = state.inputLang,
                                        targetLang = state.outputLang,
                                        model = captured.model,
                                    )
                                    onBack()
                                },
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = strings.applyToHome, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    captured.error != null -> {
                        Text(
                            text = captured.error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionFallback(
    onGrant: () -> Unit,
    onPickGallery: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Rounded.CameraAlt,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(18.dp))
        Text(strings.cameraPermissionTitle, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))
        Text(
            strings.cameraPermissionMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onGrant, modifier = Modifier.fillMaxWidth()) {
            Text(strings.grantCameraPermission)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onPickGallery, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.pickFromGallery)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBack) {
            Text(strings.back)
        }
    }
}

@Composable
private fun OverlayCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Int = 42,
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(0xA612161C))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size((size * 0.5).dp))
    }
}

@Composable
private fun CameraModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) Color(0xFF2D5F8B) else Color(0x9912161C),
        border = BorderStroke(1.dp, Color.White.copy(alpha = if (selected) 0.5f else 0.2f)),
    ) {
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}

private fun createRecognizer(scriptKey: String): TextRecognizer = when (scriptKey) {
    "japanese" -> TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build())
    "korean" -> TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
    "devanagari" -> TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
    "chinese" -> TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
    else -> TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
}

private suspend fun runMlKit(recognizer: TextRecognizer, bitmap: Bitmap): List<DetectedBlock> =
    suspendCancellableCoroutine { cont ->
        val input = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(input)
            .addOnSuccessListener { result ->
                val list = result.textBlocks.mapNotNull { blk ->
                    val box = blk.boundingBox ?: return@mapNotNull null
                    val txt = blk.text.trim()
                    if (txt.isEmpty()) null else DetectedBlock(
                        left = box.left.toFloat(),
                        top = box.top.toFloat(),
                        right = box.right.toFloat(),
                        bottom = box.bottom.toFloat(),
                        text = txt,
                    )
                }
                if (cont.isActive) cont.resume(list)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(emptyList())
            }
    }

private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap {
    val bmp = imageProxy.toBitmap()
    val rot = imageProxy.imageInfo.rotationDegrees
    if (rot == 0) return bmp
    val matrix = Matrix().apply { postRotate(rot.toFloat()) }
    return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
}

private fun loadOrientedBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream)
    } ?: return null
    val orientation = runCatching {
        context.contentResolver.openInputStream(uri)?.use { s ->
            ExifInterface(s).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    val degrees = when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    if (degrees == 0f) return raw
    val matrix = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
}

private fun scaleBitmap(src: Bitmap, maxSide: Int): Bitmap {
    val longest = maxOf(src.width, src.height)
    if (longest <= maxSide) return src
    val scale = maxSide.toFloat() / longest.toFloat()
    val w = (src.width * scale).roundToInt().coerceAtLeast(1)
    val h = (src.height * scale).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(src, w, h, true)
}

private fun bitmapToDataUrl(bitmap: Bitmap, quality: Int): String {
    val baos = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
    val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    return "data:image/jpeg;base64,$b64"
}
