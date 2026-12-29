package com.siqyin.furitranslate.camera

import kotlin.math.max
import kotlin.math.min

data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
}

/**
 * Pure JVM coordinate mapping utilities for CameraX PreviewView (`FILL_CENTER`)
 * and `ContentScale.Fit` image overlays.
 */
object TextOverlayHelper {

    /**
     * Maps a bounding box from an upright/rotated camera image (`imageWidth` x `imageHeight` after
     * applying `rotationDegrees`) onto a `FILL_CENTER` preview viewport (`viewWidth` x `viewHeight`).
     *
     * Note: ML Kit already returns bounding boxes in the upright coordinate system when created
     * with `InputImage.fromMediaImage(image, rotationDegrees)`, so callers pass the upright dimensions.
     */
    fun mapRectFillCenter(
        rectLeft: Float,
        rectTop: Float,
        rectRight: Float,
        rectBottom: Float,
        uprightImageWidth: Float,
        uprightImageHeight: Float,
        viewWidth: Float,
        viewHeight: Float,
    ): NormalizedRect {
        if (uprightImageWidth <= 0f || uprightImageHeight <= 0f || viewWidth <= 0f || viewHeight <= 0f) {
            return NormalizedRect(0f, 0f, 0f, 0f)
        }
        val scale = max(viewWidth / uprightImageWidth, viewHeight / uprightImageHeight)
        val scaledW = uprightImageWidth * scale
        val scaledH = uprightImageHeight * scale
        val offsetX = (viewWidth - scaledW) / 2f
        val offsetY = (viewHeight - scaledH) / 2f
        return NormalizedRect(
            left = rectLeft * scale + offsetX,
            top = rectTop * scale + offsetY,
            right = rectRight * scale + offsetX,
            bottom = rectBottom * scale + offsetY,
        )
    }

    /**
     * Maps a bounding box from an image (`imageWidth` x `imageHeight`) onto a `ContentScale.Fit`
     * viewport (`viewWidth` x `viewHeight`).
     */
    fun mapRectFitCenter(
        rectLeft: Float,
        rectTop: Float,
        rectRight: Float,
        rectBottom: Float,
        imageWidth: Float,
        imageHeight: Float,
        viewWidth: Float,
        viewHeight: Float,
    ): NormalizedRect {
        if (imageWidth <= 0f || imageHeight <= 0f || viewWidth <= 0f || viewHeight <= 0f) {
            return NormalizedRect(0f, 0f, 0f, 0f)
        }
        val scale = min(viewWidth / imageWidth, viewHeight / imageHeight)
        val scaledW = imageWidth * scale
        val scaledH = imageHeight * scale
        val offsetX = (viewWidth - scaledW) / 2f
        val offsetY = (viewHeight - scaledH) / 2f
        return NormalizedRect(
            left = rectLeft * scale + offsetX,
            top = rectTop * scale + offsetY,
            right = rectRight * scale + offsetX,
            bottom = rectBottom * scale + offsetY,
        )
    }

    /** Returns (width, height) after applying a 90/270 degree rotation. */
    fun uprightSize(rawWidth: Int, rawHeight: Int, rotationDegrees: Int): Pair<Int, Int> {
        val rot = ((rotationDegrees % 360) + 360) % 360
        return if (rot == 90 || rot == 270) rawHeight to rawWidth else rawWidth to rawHeight
    }

    /**
     * Computes a readable fingerprint of detected text blocks so the live translator
     * skips redundant network calls when the camera is held steady.
     */
    fun blocksSignature(texts: List<String>): String =
        texts.joinToString("\n") { it.replace(Regex("\\s+"), " ").trim() }.trim()

    /** Estimates an overlay font size (sp) that fits comfortably inside a block's height. */
    fun estimateFontSizeSp(boxHeightPx: Float, density: Float, textLength: Int): Float {
        if (density <= 0f || boxHeightPx <= 0f) return 12f
        val heightDp = boxHeightPx / density
        val base = when {
            textLength > 40 -> heightDp * 0.42f
            textLength > 18 -> heightDp * 0.56f
            else -> heightDp * 0.68f
        }
        return base.coerceIn(10f, 22f)
    }

    /** Picks the optimal ML Kit script recognizer bucket for a given source language code. */
    fun recognizerScriptFor(sourceLang: String): String = when (sourceLang.lowercase()) {
        "ja" -> "japanese"
        "ko" -> "korean"
        "hi", "mr", "ne", "anp" -> "devanagari"
        "zh-cn", "zh-tw", "zh", "yue", "auto" -> "chinese"
        else -> "latin"
    }
}
