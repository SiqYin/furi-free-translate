package com.siqyin.furitranslate

import com.siqyin.furitranslate.camera.TextOverlayHelper
import org.junit.Assert.assertEquals
import org.junit.Test

class TextOverlayHelperTest {

    @Test
    fun uprightSizeSwapsOn90And270() {
        assertEquals(640 to 480, TextOverlayHelper.uprightSize(640, 480, 0))
        assertEquals(480 to 640, TextOverlayHelper.uprightSize(640, 480, 90))
        assertEquals(640 to 480, TextOverlayHelper.uprightSize(640, 480, 180))
        assertEquals(480 to 640, TextOverlayHelper.uprightSize(640, 480, 270))
    }

    @Test
    fun mapRectFillCenterMatchesViewportScaleAndCrop() {
        // Upright image 1000x1000 rendered on 500x1000 viewport -> scale = 1.0, offsetX = -250, offsetY = 0
        val mapped = TextOverlayHelper.mapRectFillCenter(
            rectLeft = 300f,
            rectTop = 100f,
            rectRight = 700f,
            rectBottom = 200f,
            uprightImageWidth = 1000f,
            uprightImageHeight = 1000f,
            viewWidth = 500f,
            viewHeight = 1000f,
        )
        assertEquals(50f, mapped.left, 0.01f)
        assertEquals(100f, mapped.top, 0.01f)
        assertEquals(450f, mapped.right, 0.01f)
        assertEquals(200f, mapped.bottom, 0.01f)
    }

    @Test
    fun mapRectFitCenterLetterboxesProperly() {
        // Image 1000x500 fitted into 1000x1000 viewport -> scale = 1.0, offsetX = 0, offsetY = 250
        val mapped = TextOverlayHelper.mapRectFitCenter(
            rectLeft = 100f,
            rectTop = 50f,
            rectRight = 300f,
            rectBottom = 150f,
            imageWidth = 1000f,
            imageHeight = 500f,
            viewWidth = 1000f,
            viewHeight = 1000f,
        )
        assertEquals(100f, mapped.left, 0.01f)
        assertEquals(300f, mapped.top, 0.01f)
        assertEquals(300f, mapped.right, 0.01f)
        assertEquals(400f, mapped.bottom, 0.01f)
    }

    @Test
    fun recognizerScriptBuckets() {
        assertEquals("japanese", TextOverlayHelper.recognizerScriptFor("ja"))
        assertEquals("korean", TextOverlayHelper.recognizerScriptFor("ko"))
        assertEquals("devanagari", TextOverlayHelper.recognizerScriptFor("hi"))
        assertEquals("chinese", TextOverlayHelper.recognizerScriptFor("auto"))
        assertEquals("chinese", TextOverlayHelper.recognizerScriptFor("zh-CN"))
        assertEquals("latin", TextOverlayHelper.recognizerScriptFor("fr"))
    }
}
