package com.siqyin.furitranslate.desktop

import java.awt.Desktop
import java.awt.Graphics2D
import java.awt.Image
import java.awt.Rectangle
import java.awt.RenderingHints
import java.awt.Robot
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.util.Base64
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.math.roundToInt

object DesktopPlatform {

    val osName: String = System.getProperty("os.name").orEmpty().lowercase()
    val isWindows: Boolean = osName.contains("win")
    val isLinux: Boolean = osName.contains("linux")

    val platformDisplayName: String = when {
        isWindows -> "Windows"
        isLinux -> "Linux"
        else -> "Desktop"
    }

    fun detectSystemDarkTheme(): Boolean = runCatching {
        when {
            isWindows -> {
                val proc = ProcessBuilder(
                    "reg", "query",
                    "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
                    "/v", "AppsUseLightTheme",
                ).redirectErrorStream(true).start()
                val out = proc.inputStream.bufferedReader().readText()
                proc.waitFor()
                Regex("AppsUseLightTheme\\s+REG_DWORD\\s+0x([0-9a-fA-F]+)").find(out)
                    ?.groupValues?.getOrNull(1)?.toIntOrNull(16) == 0
            }
            isLinux -> {
                val gtkTheme = System.getenv("GTK_THEME").orEmpty().lowercase()
                if (gtkTheme.contains("dark")) return@runCatching true
                val proc = ProcessBuilder("gsettings", "get", "org.gnome.desktop.interface", "color-scheme")
                    .redirectErrorStream(true).start()
                val out = proc.inputStream.bufferedReader().readText().lowercase()
                proc.waitFor()
                out.contains("dark")
            }
            else -> false
        }
    }.getOrDefault(false)

    fun openUrl(url: String) {
        if (isLinux) {
            val ok = runCatching {
                ProcessBuilder("xdg-open", url).start()
                true
            }.getOrDefault(false)
            if (ok) return
        }
        val desktopOk = runCatching {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI(url))
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (!desktopOk && isWindows) {
            runCatching { ProcessBuilder("cmd", "/c", "start", "", url).start() }
        }
    }

    fun pickImageFile(): File? {
        var result: File? = null
        val action = Runnable {
            val chooser = JFileChooser().apply {
                fileFilter = FileNameExtensionFilter(
                    "Images (PNG, JPG, WEBP, BMP, GIF)",
                    "png", "jpg", "jpeg", "webp", "bmp", "gif",
                )
            }
            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                result = chooser.selectedFile
            }
        }
        if (SwingUtilities.isEventDispatchThread()) {
            action.run()
        } else {
            SwingUtilities.invokeAndWait(action)
        }
        return result
    }

    fun readImageFromClipboard(): BufferedImage? = runCatching {
        val clipboard = Toolkit.getDefaultToolkit().systemClipboard
        if (!clipboard.isDataFlavorAvailable(DataFlavor.imageFlavor)) return@runCatching null
        val img = clipboard.getData(DataFlavor.imageFlavor) as? Image ?: return@runCatching null
        toBufferedImage(img)
    }.getOrNull()

    fun captureFullScreen(): BufferedImage? = runCatching {
        val bounds: Rectangle = Rectangle(Toolkit.getDefaultToolkit().screenSize)
        Robot().createScreenCapture(bounds)
    }.getOrNull()

    fun loadImageFile(file: File): BufferedImage? = runCatching {
        ImageIO.read(file)
    }.getOrNull()

    fun scaleImage(src: BufferedImage, maxSide: Int = 1600): BufferedImage {
        val rgb = BufferedImage(src.width, src.height, BufferedImage.TYPE_INT_RGB).also { dst ->
            val g: Graphics2D = dst.createGraphics()
            g.drawImage(src, 0, 0, java.awt.Color.WHITE, null)
            g.dispose()
        }
        val longest = maxOf(rgb.width, rgb.height)
        if (longest <= maxSide) return rgb
        val ratio = maxSide.toDouble() / longest.toDouble()
        val w = (rgb.width * ratio).roundToInt().coerceAtLeast(1)
        val h = (rgb.height * ratio).roundToInt().coerceAtLeast(1)
        return BufferedImage(w, h, BufferedImage.TYPE_INT_RGB).also { dst ->
            val g = dst.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
            g.drawImage(rgb, 0, 0, w, h, null)
            g.dispose()
        }
    }

    fun bufferedImageToDataUrl(image: BufferedImage, quality: Float = 0.85f): String {
        val rgb = scaleImage(image, maxSide = 1600)
        val baos = ByteArrayOutputStream()
        val writers = ImageIO.getImageWritersByFormatName("jpeg")
        if (writers.hasNext()) {
            val writer = writers.next()
            val param = writer.defaultWriteParam.apply {
                compressionMode = ImageWriteParam.MODE_EXPLICIT
                compressionQuality = quality
            }
            ImageIO.createImageOutputStream(baos).use { ios ->
                writer.output = ios
                writer.write(null, IIOImage(rgb, null, null), param)
                writer.dispose()
            }
        } else {
            ImageIO.write(rgb, "jpg", baos)
        }
        val b64 = Base64.getEncoder().encodeToString(baos.toByteArray())
        return "data:image/jpeg;base64,$b64"
    }

    private fun toBufferedImage(img: Image): BufferedImage {
        if (img is BufferedImage) return img
        val w = img.getWidth(null).coerceAtLeast(1)
        val h = img.getHeight(null).coerceAtLeast(1)
        return BufferedImage(w, h, BufferedImage.TYPE_INT_RGB).also { dst ->
            val g = dst.createGraphics()
            g.drawImage(img, 0, 0, java.awt.Color.WHITE, null)
            g.dispose()
        }
    }
}
