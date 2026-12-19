package com.omgitsthecow.lordfarquad

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Base64
import java.io.File
import android.view.MotionEvent
import android.view.View
import android.view.animation.BounceInterpolator
import kotlin.math.min

/**
 * Lord Far-Quad: a perfectly original parody kingdom.
 *
 * On launch, the castle ring patio appears and a banner drops in bearing
 * His Tininess's decree. Tap anywhere to replay the banner drop and hear
 * the next decree. Definitely not about anyone in particular.
 */
class MainActivity : Activity() {
    private var player: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(FarQuadView(this) { playWelcomeSong() })
        playWelcomeSong()
    }

    /**
     * Plays the kingdom's welcome song: an original track by the author,
     * shipped base64-encoded in assets/welcome_song.b64 (decoded to cache
     * on first play) so it can live in the repo as text.
     * Long-press the patio to hear it again. No, no, no, no, no.
     */
    private fun playWelcomeSong() {
        val songFile = File(cacheDir, "welcome_song.mp3")
        if (!songFile.exists()) {
            try {
                val encoded = assets.open("welcome_song.b64").bufferedReader().readText()
                songFile.writeBytes(Base64.decode(encoded, Base64.DEFAULT))
            } catch (e: Exception) {
                return // It's quiet. Too quiet.
            }
        }
        player?.release()
        player = MediaPlayer().apply {
            setDataSource(songFile.absolutePath)
            setOnCompletionListener { it.release(); if (player === it) player = null }
            prepare()
            start()
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}

class FarQuadView(context: Context, private val onLongPress: () -> Unit = {}) : View(context) {

    private val decrees = listOf(
        "Many of your code done here will be trivial when I relaunch it in the future, but improved.",
        "Many of you will starve to death... But it's a sacrifice I'm willing to make.",
        "Your little app is adorable. I shall build the same thing, but with a blue banner.",
        "Privacy is very important to me. That is why I collect it all personally.",
        "I did not copy your idea. I merely arrived at it later, with more lawyers.",
        "Behold my kingdom: every wall has ears, and every ear has a feed."
    )
    private var decreeIndex = 0
    private var bannerProgress = 0f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        dropBanner()
        setOnLongClickListener { onLongPress(); true }
    }

    private fun dropBanner() {
        bannerProgress = 0f
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1100
            interpolator = BounceInterpolator()
            addUpdateListener {
                bannerProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // Let View handle long-press detection (replay the welcome song)
        val handled = super.onTouchEvent(event)
        if (event.action == MotionEvent.ACTION_UP && event.eventTime - event.downTime < 400) {
            decreeIndex = (decreeIndex + 1) % decrees.size
            dropBanner()
            return true
        }
        return handled || event.action == MotionEvent.ACTION_DOWN
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val u = min(w, h) / 100f

        // Sky and patio ground
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(135, 183, 217)
        canvas.drawRect(0f, 0f, w, h * 0.45f, paint)
        paint.color = Color.rgb(203, 185, 138)
        canvas.drawRect(0f, h * 0.45f, w, h, paint)

        drawTower(canvas, w * 0.06f, h * 0.14f, u)
        drawTower(canvas, w * 0.94f - 18f * u, h * 0.14f, u)

        // Kingdom title
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 7.5f * u
        paint.setShadowLayer(3f, 2f, 2f, Color.rgb(91, 74, 53))
        canvas.drawText("DULOC-ISH", w / 2f, h * 0.20f, paint)
        paint.clearShadowLayer()
        paint.textSize = 2.8f * u
        canvas.drawText("A PERFECTLY ORIGINAL KINGDOM", w / 2f, h * 0.245f, paint)

        drawBanner(canvas, w, h, u)
        if (decrees[decreeIndex].contains("starve")) drawStarvingPeasants(canvas, w, h, u)
        drawLord(canvas, w, h, u)

        // Ring patio
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(232, 215, 168)
        canvas.drawOval(RectF(w * 0.10f, h * 0.86f, w * 0.90f, h * 0.985f), paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.4f * u
        paint.color = Color.rgb(138, 109, 59)
        canvas.drawOval(RectF(w * 0.10f, h * 0.86f, w * 0.90f, h * 0.985f), paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(91, 74, 53)
        paint.textSize = 3f * u
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        canvas.drawText("tap for another decree", w / 2f, h * 0.995f, paint)
    }

    private fun drawTower(canvas: Canvas, x: Float, y: Float, u: Float) {
        val tw = 18f * u
        val th = 34f * u
        // Roof
        paint.color = Color.rgb(122, 46, 53)
        val roof = Path().apply {
            moveTo(x + tw / 2f, y - 7f * u)
            lineTo(x + tw, y)
            lineTo(x, y)
            close()
        }
        canvas.drawPath(roof, paint)
        // Body
        paint.color = Color.rgb(155, 149, 141)
        canvas.drawRoundRect(RectF(x, y, x + tw, y + th), 2f * u, 2f * u, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.7f * u
        paint.color = Color.rgb(111, 106, 99)
        canvas.drawRoundRect(RectF(x, y, x + tw, y + th), 2f * u, 2f * u, paint)
        paint.style = Paint.Style.FILL
        // Door
        paint.color = Color.rgb(60, 51, 43)
        canvas.drawRoundRect(
            RectF(x + tw * 0.32f, y + th * 0.55f, x + tw * 0.68f, y + th),
            3f * u, 3f * u, paint
        )
    }

    private fun drawBanner(canvas: Canvas, w: Float, h: Float, u: Float) {
        val bannerW = w * 0.86f
        val bannerH = h * 0.34f
        val left = (w - bannerW) / 2f
        val topFinal = h * 0.28f
        val top = topFinal - (1f - bannerProgress) * (bannerH + topFinal)
        val rect = RectF(left, top, left + bannerW, top + bannerH)

        paint.color = Color.rgb(244, 227, 178)
        canvas.drawRoundRect(rect, 3f * u, 3f * u, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.1f * u
        paint.color = Color.rgb(122, 46, 53)
        canvas.drawRoundRect(rect, 3f * u, 3f * u, paint)
        paint.style = Paint.Style.FILL

        // Blue crest with the tall white f
        val crestSize = 17f * u
        val crestLeft = w / 2f - crestSize / 2f
        val crestTop = top + 3f * u
        paint.color = Color.rgb(66, 103, 216)
        canvas.drawRoundRect(
            RectF(crestLeft, crestTop, crestLeft + crestSize, crestTop + crestSize),
            2.5f * u, 2.5f * u, paint
        )
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.8f * u
        paint.color = Color.rgb(217, 164, 65)
        canvas.drawRoundRect(
            RectF(crestLeft, crestTop, crestLeft + crestSize, crestTop + crestSize),
            2.5f * u, 2.5f * u, paint
        )
        paint.style = Paint.Style.FILL
        drawFCrest(canvas, crestLeft, crestTop, crestSize)

        // Decree text, wrapped
        paint.color = Color.rgb(43, 33, 24)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 4.6f * u
        val lines = wrapText("\u201C${decrees[decreeIndex]}\u201D", bannerW - 10f * u, paint)
        var ty = crestTop + crestSize + 7f * u
        for (line in lines) {
            canvas.drawText(line, w / 2f, ty, paint)
            ty += 6f * u
        }
        paint.color = Color.rgb(122, 46, 53)
        paint.textSize = 2.7f * u
        canvas.drawText(
            "— LORD FAR-QUAD, DEFINITELY NOT ANYONE ELSE",
            w / 2f, top + bannerH - 3.5f * u, paint
        )
    }

    /** The tall white lowercase f with the diamond tip, on blue. */
    private fun drawFCrest(canvas: Canvas, x: Float, y: Float, size: Float) {
        val s = size / 100f
        paint.color = Color.WHITE
        val f = Path().apply {
            moveTo(x + 44f * s, y + 92f * s)
            lineTo(x + 44f * s, y + 40f * s)
            lineTo(x + 24f * s, y + 40f * s)
            lineTo(x + 34f * s, y + 31f * s)
            lineTo(x + 44f * s, y + 31f * s)
            lineTo(x + 44f * s, y + 20f * s)
            lineTo(x + 62f * s, y + 4f * s)
            lineTo(x + 78f * s, y + 20f * s)
            lineTo(x + 60f * s, y + 37f * s)
            lineTo(x + 60f * s, y + 31f * s)
            lineTo(x + 76f * s, y + 31f * s)
            lineTo(x + 66f * s, y + 40f * s)
            lineTo(x + 60f * s, y + 40f * s)
            lineTo(x + 60f * s, y + 92f * s)
            close()
        }
        canvas.drawPath(f, paint)
    }

    private fun drawLord(canvas: Canvas, w: Float, h: Float, u: Float) {
        val cx = w / 2f
        val groundY = h * 0.875f
        // Cape
        paint.color = Color.rgb(122, 46, 53)
        val cape = Path().apply {
            moveTo(cx - 6f * u, groundY - 13f * u)
            lineTo(cx + 6f * u, groundY - 13f * u)
            lineTo(cx + 9f * u, groundY)
            lineTo(cx - 9f * u, groundY)
            close()
        }
        canvas.drawPath(cape, paint)
        // Body (appropriately compact)
        paint.color = Color.rgb(58, 58, 92)
        canvas.drawRoundRect(
            RectF(cx - 4.5f * u, groundY - 13f * u, cx + 4.5f * u, groundY - 1f * u),
            2f * u, 2f * u, paint
        )
        // Head
        paint.color = Color.rgb(240, 205, 170)
        canvas.drawCircle(cx, groundY - 16.5f * u, 4.2f * u, paint)
        // Crown
        paint.color = Color.rgb(217, 164, 65)
        val crown = Path().apply {
            moveTo(cx - 4f * u, groundY - 19.5f * u)
            lineTo(cx - 4f * u, groundY - 23f * u)
            lineTo(cx - 2f * u, groundY - 20.5f * u)
            lineTo(cx, groundY - 24f * u)
            lineTo(cx + 2f * u, groundY - 20.5f * u)
            lineTo(cx + 4f * u, groundY - 23f * u)
            lineTo(cx + 4f * u, groundY - 19.5f * u)
            close()
        }
        canvas.drawPath(crown, paint)
        // Name plate
        paint.color = Color.rgb(122, 46, 53)
        val plateW = 34f * u
        canvas.drawRoundRect(
            RectF(cx - plateW / 2f, groundY + 1.5f * u, cx + plateW / 2f, groundY + 6.5f * u),
            2.5f * u, 2.5f * u, paint
        )
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 3.2f * u
        canvas.drawText("HIS TININESS", cx, groundY + 5.2f * u, paint)
    }

    /** The peasants receive the news with appropriate enthusiasm. */
    private fun drawStarvingPeasants(canvas: Canvas, w: Float, h: Float, u: Float) {
        val groundY = h * 0.875f
        // Fading peasant silhouettes with empty bowls, flanking His Tininess
        val spots = listOf(0.14f, 0.26f, 0.74f, 0.86f)
        spots.forEachIndexed { i, fx ->
            val cx = w * fx
            val alpha = 200 - i * 35
            paint.color = Color.argb(alpha, 70, 62, 55)
            canvas.drawCircle(cx, groundY - 11f * u, 3f * u, paint)
            canvas.drawRoundRect(
                RectF(cx - 3.2f * u, groundY - 8f * u, cx + 3.2f * u, groundY),
                2f * u, 2f * u, paint
            )
            // Empty bowl held hopefully upward
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 0.8f * u
            paint.color = Color.argb(alpha, 90, 70, 45)
            canvas.drawArc(
                RectF(cx + 2.5f * u, groundY - 9f * u, cx + 8.5f * u, groundY - 4f * u),
                0f, 180f, false, paint
            )
            paint.style = Paint.Style.FILL
        }
        // Official stamp of approval
        paint.color = Color.argb(215, 160, 40, 45)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 4.2f * u
        canvas.save()
        canvas.rotate(-8f, w / 2f, h * 0.665f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.7f * u
        canvas.drawRoundRect(
            RectF(w * 0.22f, h * 0.64f, w * 0.78f, h * 0.69f), 2f * u, 2f * u, paint
        )
        paint.style = Paint.Style.FILL
        canvas.drawText("SACRIFICE ACCEPTED", w / 2f, h * 0.678f, paint)
        canvas.restore()
    }

    private fun wrapText(text: String, maxWidth: Float, paint: Paint): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
            } else {
                if (current.isNotEmpty()) lines.add(current)
                current = word
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        return lines
    }
}
