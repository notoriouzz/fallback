package io.github.notoriouzz.fallback.tools

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File

/** Draws the filled-in family plan fields as a PNG and opens the share sheet. Nothing is uploaded by the app. */
object PlanImage {
    private const val WIDTH = 1080
    private const val PAD = 64

    fun render(title: String, entries: List<Pair<String, String>>, footer: String): Bitmap {
        val textWidth = WIDTH - 2 * PAD
        fun paint(size: Float, bold: Boolean, color: Int) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        fun layout(text: String, p: TextPaint) =
            StaticLayout.Builder.obtain(text, 0, text.length, p, textWidth).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()

        val titleL = layout(title, paint(64f, true, Color.WHITE))
        val blocks = entries.map { (label, value) ->
            layout(label, paint(36f, true, 0xFF1F5F5B.toInt())) to layout(value, paint(44f, false, 0xFF191C1B.toInt()))
        }
        val footerL = layout(footer, paint(30f, false, 0xFF404944.toInt()))
        val header = titleL.height + 2 * PAD
        val body = blocks.sumOf { (l, v) -> l.height + v.height + 64 }
        val height = header + PAD + body + footerL.height + PAD

        val bmp = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(0xFFFBFDF9.toInt())
        c.drawRect(0f, 0f, WIDTH.toFloat(), header.toFloat(), Paint().apply { color = 0xFF1F5F5B.toInt() })
        var y = PAD.toFloat()
        fun draw(l: StaticLayout) { c.save(); c.translate(PAD.toFloat(), y); l.draw(c); c.restore(); y += l.height }
        draw(titleL)
        y = (header + PAD).toFloat()
        blocks.forEach { (l, v) -> draw(l); y += 8; draw(v); y += 56 }
        draw(footerL)
        return bmp
    }

    fun share(context: Context, bitmap: Bitmap, chooserTitle: String) {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "noodplan.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, chooserTitle))
    }
}
