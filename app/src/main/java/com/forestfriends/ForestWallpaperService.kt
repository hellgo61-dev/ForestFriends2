package com.forestfriends

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Forest Friends: lightweight vector-animated live wallpaper prototype. */
class ForestWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = ForestEngine()

    inner class ForestEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var visible = false
        private var widthPx = 1
        private var heightPx = 1
        private var frame = 0f
        private var lastInteraction = System.currentTimeMillis()
        private var touchX = -1f
        private var touchY = -1f
        private var foxX = .28f
        private var otterX = .49f
        private val random = Random(12)
        private val rain = List(48) { Pair(random.nextFloat(), random.nextFloat()) }
        private val loop = object : Runnable {
            override fun run() {
                drawScene()
                if (visible) handler.postDelayed(this, 33L)
            }
        }

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            handler.removeCallbacks(loop)
            if (visible) handler.post(loop)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            widthPx = width.coerceAtLeast(1)
            heightPx = height.coerceAtLeast(1)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(loop)
            super.onSurfaceDestroyed(holder)
        }

        override fun onTouchEvent(event: MotionEvent) {
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    touchX = event.x
                    touchY = event.y
                    lastInteraction = System.currentTimeMillis()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    lastInteraction = System.currentTimeMillis()
                    touchX = -1f
                    touchY = -1f
                }
            }
        }

        private fun setColor(color: Int, style: Paint.Style = Paint.Style.FILL, stroke: Float = 1f) {
            paint.color = color
            paint.style = style
            paint.strokeWidth = stroke
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeJoin = Paint.Join.ROUND
        }

        private fun oval(c: Canvas, x: Float, y: Float, rx: Float, ry: Float, color: Int) {
            setColor(color)
            c.drawOval(x - rx, y - ry, x + rx, y + ry, paint)
        }

        private fun roundRect(c: Canvas, l: Float, t: Float, r: Float, b: Float, radius: Float, color: Int) {
            setColor(color)
            c.drawRoundRect(l, t, r, b, radius, radius, paint)
        }

        private fun path(c: Canvas, color: Int, block: Path.() -> Unit) {
            val p = Path().apply(block)
            setColor(color)
            c.drawPath(p, paint)
        }

        private fun drawScene() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas() ?: return
                val c = canvas
                val w = widthPx.toFloat()
                val h = heightPx.toFloat()
                val now = System.currentTimeMillis()
                val prefs = getSharedPreferences("forest", MODE_PRIVATE)
                val night = prefs.getInt("time", 0) == 4 || (prefs.getInt("time", 0) == 0 && (now / 1000L) % 1800L > 1450L)
                val season = prefs.getInt("season", 0)
                val weather = prefs.getInt("weather", 0)
                val scale = (.62f + prefs.getInt("scale", 50) / 100f * .55f).coerceIn(.55f, 1.25f)
                val sleeping = now - lastInteraction > 30_000L
                val skyTop = if (night) Color.rgb(38, 65, 91) else Color.rgb(139, 211, 230)
                val skyBottom = if (night) Color.rgb(112, 142, 157) else Color.rgb(225, 244, 207)
                val shader = android.graphics.LinearGradient(0f, 0f, 0f, h, skyTop, skyBottom, android.graphics.Shader.TileMode.CLAMP)
                paint.shader = shader
                c.drawRect(0f, 0f, w, h, paint)
                paint.shader = null

                // Soft clouds and distant hills
                oval(c, w * .18f, h * .18f, w * .12f, h * .055f, if (night) 0xFF7894A7.toInt() else 0xFFF4FBF7.toInt())
                oval(c, w * .24f, h * .16f, w * .075f, h * .05f, if (night) 0xFF7894A7.toInt() else 0xFFF4FBF7.toInt())
                oval(c, w * .78f, h * .24f, w * .18f, h * .10f, if (night) 0xFF486D70.toInt() else 0xFF9BD5A5.toInt())
                oval(c, w * .36f, h * .34f, w * .43f, h * .18f, if (night) 0xFF426E62.toInt() else 0xFF9BCB91.toInt())
                oval(c, w * .88f, h * .39f, w * .35f, h * .19f, if (night) 0xFF315D51.toInt() else 0xFF72B982.toInt())

                // Main meadow
                path(c, if (night) 0xFF315F4C.toInt() else when (season) { 3 -> 0xFFB5A66C.toInt(); 4 -> 0xFFE4F0E5.toInt(); else -> 0xFF8DCE83.toInt() }) {
                    moveTo(0f, h * .52f); quadTo(w * .42f, h * .43f, w, h * .53f); lineTo(w, h); lineTo(0f, h); close()
                }
                oval(c, w * .18f, h * .61f, w * .35f, h * .16f, if (night) 0xFF47765A.toInt() else 0xFF9EDC8B.toInt())
                oval(c, w * .79f, h * .64f, w * .34f, h * .18f, if (night) 0xFF376C54.toInt() else 0xFF7CC576.toInt())

                // Storybook tree on left
                roundRect(c, w * .055f, h * .25f, w * .105f, h * .72f, w * .025f, 0xFF956747.toInt())
                oval(c, w * .10f, h * .22f, w * .19f, h * .17f, if (night) 0xFF285A4B.toInt() else 0xFF4D9D62.toInt())
                oval(c, w * .22f, h * .20f, w * .14f, h * .13f, if (night) 0xFF2C684E.toInt() else 0xFF67B66D.toInt())
                oval(c, w * .02f, h * .29f, w * .12f, h * .12f, if (night) 0xFF347454.toInt() else 0xFF79C477.toInt())

                // Waterfall and pond
                roundRect(c, w * .72f, h * .38f, w * .94f, h * .58f, w * .06f, if (night) 0xFF617D8D.toInt() else 0xFF9CAFC0.toInt())
                roundRect(c, w * .77f, h * .40f, w * .91f, h * .61f, w * .025f, if (night) 0xFF4D9EB8.toInt() else 0xFF83D5E9.toInt())
                oval(c, w * .82f, h * .70f, w * .23f, h * .075f, if (night) 0xFF367F9C.toInt() else 0xFF56BBD4.toInt())
                for (i in 0..4) {
                    setColor(0x88FFFFFF.toInt(), Paint.Style.STROKE, 2f)
                    c.drawArc(w * (.76f + i * .027f), h * .42f, w * (.79f + i * .027f), h * .61f, 90f, 180f, false, paint)
                }

                // Flowers and tiny plants
                for (i in 0..24) {
                    val x = w * ((i * 73 % 97) / 100f)
                    val y = h * (.77f + (i % 4) * .045f)
                    setColor(if (i % 3 == 0) 0xFFFFD4E3.toInt() else if (i % 3 == 1) 0xFFFFF1B5.toInt() else 0xFFE8F8FF.toInt())
                    c.drawCircle(x, y, w * .008f, paint)
                    c.drawCircle(x - w * .009f, y + h * .008f, w * .006f, paint)
                    c.drawCircle(x + w * .009f, y + h * .008f, w * .006f, paint)
                    oval(c, x, y + h * .012f, w * .006f, h * .006f, 0xFFFFC95D.toInt())
                }

                // Small drifting leaves
                for (i in 0..5) {
                    val x = ((i * 157f + frame * (0.18f + i * .015f)) % (w + 30f)) - 15f
                    val y = h * (.20f + (i % 3) * .09f) + sin(frame * .025f + i) * 7f
                    c.save(); c.rotate(sin(frame * .035f + i) * 25f, x, y)
                    oval(c, x, y, w * .012f, h * .008f, 0xFF75B96D.toInt())
                    c.restore()
                }

                if (weather == 2) {
                    rain.forEachIndexed { i, p ->
                        val x = p.first * w
                        val y = ((p.second * h + frame * 5f) % h)
                        setColor(0xAAE7F7FF.toInt(), Paint.Style.STROKE, 2f)
                        c.drawLine(x, y, x - 5f, y + 13f, paint)
                    }
                } else if (weather == 3) {
                    rain.forEachIndexed { i, p ->
                        val x = (p.first * w + sin(frame * .02f + i) * 12f)
                        val y = ((p.second * h + frame * 1.3f) % h)
                        oval(c, x, y, 2.5f, 2.5f, Color.WHITE)
                    }
                }

                // Character positions. Fox and otter play; squirrel naps.
                val playful = if (sleeping) 0f else sin(frame * .055f) * w * .018f
                val foxBase = if (touchX >= 0f) (touchX / w).coerceIn(.12f, .56f) else foxX + playful / w
                val otterBase = if (touchX >= 0f) (touchX / w + .18f).coerceIn(.28f, .72f) else otterX - playful / w
                val floor = h * .72f
                drawFox(c, w * foxBase, floor + if (sleeping) 0f else sin(frame * .12f) * h * .008f, scale, frame, sleeping)
                drawOtter(c, w * otterBase, floor + if (sleeping) 0f else sin(frame * .12f + 1.4f) * h * .008f, scale, frame, sleeping)
                drawSquirrel(c, w * .80f, h * .72f, scale * .92f, frame, true)
                // Small floating sleep marks reinforce Moss's resting state.
                val zLift = sin(frame * .035f) * 5f
                setColor(0xFF6F91C8.toInt())
                paint.textSize = (w * .025f).coerceIn(14f, 30f)
                c.drawText("Z", w * .84f, h * .56f - zLift, paint)
                paint.textSize = (w * .018f).coerceIn(11f, 22f)
                c.drawText("z", w * .88f, h * .52f - zLift, paint)
                if (touchX >= 0f) oval(c, touchX, touchY, 11f, 11f, 0x66FFFFFF)
                frame += 1f
            } catch (_: Exception) {
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas)
            }
        }

        private fun drawFox(c: Canvas, x: Float, y: Float, scale: Float, t: Float, sleep: Boolean) {
            c.save(); c.translate(x, y); c.scale(scale, scale)
            val bob = if (sleep) 0f else sin(t * .12f) * 3.5f
            c.translate(0f, bob)
            oval(c, 0f, 30f, 42f, 8f, 0x33000000)
            // Alternating paws create a soft walk/run cycle.
            val gait = if (sleep) 0f else sin(t * .22f) * 7f
            oval(c, -18f + gait, 25f, 8f, 12f, 0xFF252638.toInt())
            oval(c, 17f - gait, 25f, 8f, 12f, 0xFF252638.toInt())
            // tail and blue flame
            c.save(); c.rotate(sin(t * .10f) * 12f, -28f, 2f)
            oval(c, -38f, 1f, 25f, 31f, 0xFF252638.toInt())
            oval(c, -48f, -18f, 15f, 20f, 0xFF303246.toInt())
            val flamePulse = if (sleep) 0f else sin(t * .28f) * 4f
            c.save(); c.scale(1f, 1f + flamePulse / 35f, -48f, -52f)
            path(c, 0xFF168CFF.toInt()) { moveTo(-53f, -35f); quadTo(-74f, -61f, -48f, -78f); quadTo(-47f, -59f, -34f, -69f); quadTo(-26f, -45f, -42f, -34f); close() }
            path(c, 0xFF75E8FF.toInt()) { moveTo(-49f, -42f); quadTo(-58f, -57f, -46f, -65f); quadTo(-45f, -51f, -38f, -55f); quadTo(-36f, -44f, -49f, -42f); close() }
            c.restore()
            c.restore()
            // ears
            path(c, 0xFF252638.toInt()) { moveTo(-25f, -33f); lineTo(-34f, -78f); lineTo(-5f, -54f); close() }
            path(c, 0xFF252638.toInt()) { moveTo(8f, -52f); lineTo(34f, -82f); lineTo(31f, -31f); close() }
            path(c, 0xFF77798C.toInt()) { moveTo(-27f, -48f); lineTo(-29f, -69f); lineTo(-14f, -55f); close() }
            path(c, 0xFF77798C.toInt()) { moveTo(17f, -54f); lineTo(29f, -69f); lineTo(27f, -45f); close() }
            oval(c, 0f, -2f, 34f, 37f, 0xFF252638.toInt())
            oval(c, 1f, 17f, 21f, 16f, 0xFF9A9BAA.toInt())
            oval(c, -12f, -8f, 5f, 8f, 0xFF63BFFF.toInt()); oval(c, 12f, -8f, 5f, 8f, 0xFF63BFFF.toInt())
            oval(c, -13f, -10f, 1.7f, 3f, Color.WHITE); oval(c, 11f, -10f, 1.7f, 3f, Color.WHITE)
            if (sleep) {
                setColor(0xFF151827.toInt(), Paint.Style.STROKE, 2.5f); c.drawArc(-18f, -9f, -7f, 1f, 0f, 180f, false, paint); c.drawArc(7f, -9f, 18f, 1f, 0f, 180f, false, paint)
            } else {
                oval(c, 0f, 5f, 3f, 2.5f, 0xFF24202A.toInt())
                setColor(0xFF9E566A.toInt()); c.drawArc(-7f, 5f, 7f, 17f, 0f, 180f, false, paint)
            }
            oval(c, -23f, 7f, 5f, 3f, 0x66FF9AAE); oval(c, 23f, 7f, 5f, 3f, 0x66FF9AAE)
            oval(c, -19f, 28f, 10f, 6f, 0xFF252638.toInt()); oval(c, 18f, 28f, 10f, 6f, 0xFF252638.toInt())
            c.restore()
        }

        private fun drawSquirrel(c: Canvas, x: Float, y: Float, scale: Float, t: Float, sleep: Boolean) {
            c.save(); c.translate(x, y); c.scale(scale, scale)
            oval(c, 0f, 29f, 39f, 7f, 0x33000000)
            val breath = if (sleep) sin(t * .045f) * 1.8f else sin(t * .12f) * 2.5f
            // big curled tail gently sways even while napping
            c.save(); c.rotate(sin(t * .055f) * if (sleep) 2.5f else 7f, 25f, -10f)
            oval(c, 31f, -12f, 28f, 33f, 0xFFFFC85D.toInt())
            oval(c, 36f, -17f, 16f, 20f, 0xFFFFE18A.toInt())
            c.restore()
            // body and head
            oval(c, 0f, 12f + breath, 27f, 25f + breath, 0xFFFFC94F.toInt())
            oval(c, -1f, -17f, 28f, 28f, 0xFFFFD76A.toInt())
            oval(c, -20f, -36f, 8f, 10f, 0xFFFFC94F.toInt()); oval(c, 18f, -36f, 8f, 10f, 0xFFFFC94F.toInt())
            oval(c, -20f, -36f, 4f, 5f, 0xFFFFA6A6.toInt()); oval(c, 18f, -36f, 4f, 5f, 0xFFFFA6A6.toInt())
            // leafy tuft
            path(c, 0xFF56A85B.toInt()) { moveTo(-5f, -40f); quadTo(-22f, -61f, -27f, -45f); quadTo(-15f, -42f, -8f, -30f); close() }
            path(c, 0xFF76C96D.toInt()) { moveTo(-2f, -39f); quadTo(0f, -66f, 16f, -55f); quadTo(9f, -43f, 1f, -31f); close() }
            oval(c, -10f, -18f, 3.5f, 5f, 0xFF5C4637.toInt()); oval(c, 10f, -18f, 3.5f, 5f, 0xFF5C4637.toInt())
            if (sleep) {
                setColor(0xFF6A4D35.toInt(), Paint.Style.STROKE, 2.2f); c.drawArc(-16f, -19f, -5f, -9f, 0f, 180f, false, paint); c.drawArc(5f, -19f, 16f, -9f, 0f, 180f, false, paint)
                oval(c, 0f, 3f, 3f, 2f, 0xFF8C5D48.toInt())
            } else {
                oval(c, 0f, -1f, 3f, 2.5f, 0xFF8C5D48.toInt())
            }
            oval(c, -19f, -3f, 4f, 3f, 0x66FF8C9D); oval(c, 19f, -3f, 4f, 3f, 0x66FF8C9D)
            oval(c, -14f, 31f, 9f, 5f, 0xFFFFB83D.toInt()); oval(c, 14f, 31f, 9f, 5f, 0xFFFFB83D.toInt())
            c.restore()
        }

        private fun drawOtter(c: Canvas, x: Float, y: Float, scale: Float, t: Float, sleep: Boolean) {
            c.save(); c.translate(x, y); c.scale(scale, scale)
            oval(c, 0f, 30f, 42f, 8f, 0x33000000)
            val paddle = if (sleep) 0f else sin(t * .20f) * 6f
            oval(c, -18f + paddle, 25f, 9f, 12f, 0xFFFFF8EE.toInt())
            oval(c, 18f - paddle, 25f, 9f, 12f, 0xFFFFF8EE.toInt())
            // long tail with a dangling water orb
            c.save(); c.rotate(sin(t * .11f) * 9f, 29f, 12f)
            oval(c, 31f, 9f, 14f, 29f, 0xFFFFF8EE.toInt())
            c.save(); c.rotate(sin(t * .17f) * 10f, 35f, -19f)
            oval(c, 35f, -19f, 12f, 12f, 0xFF8AE5FF.toInt())
            oval(c, 31f, -23f, 3f, 3f, Color.WHITE)
            c.restore(); c.restore()
            // body, ears and face
            oval(c, 0f, 12f, 30f, 29f, 0xFFFFF8EE.toInt())
            oval(c, 0f, -17f, 29f, 29f, 0xFFFFFCF7.toInt())
            oval(c, -25f, -37f, 8f, 9f, 0xFF8A6A61.toInt()); oval(c, 25f, -37f, 8f, 9f, 0xFF8A6A61.toInt())
            oval(c, -10f, -18f, 4f, 5f, 0xFF493A37.toInt()); oval(c, 10f, -18f, 4f, 5f, 0xFF493A37.toInt())
            oval(c, -11f, -20f, 1.5f, 2f, Color.WHITE); oval(c, 9f, -20f, 1.5f, 2f, Color.WHITE)
            oval(c, 0f, -5f, 4f, 3f, 0xFF76564E.toInt())
            if (sleep) {
                setColor(0xFF76564E.toInt(), Paint.Style.STROKE, 2.2f); c.drawArc(-17f, -19f, -6f, -9f, 0f, 180f, false, paint); c.drawArc(6f, -19f, 17f, -9f, 0f, 180f, false, paint)
            } else {
                setColor(0xFFB46B75.toInt()); c.drawArc(-7f, -4f, 7f, 9f, 0f, 180f, false, paint)
            }
            oval(c, -22f, -3f, 5f, 3f, 0x66FF9DAF); oval(c, 22f, -3f, 5f, 3f, 0x66FF9DAF)
            oval(c, -18f, 31f, 11f, 6f, 0xFFE6D8D0.toInt()); oval(c, 18f, 31f, 11f, 6f, 0xFFE6D8D0.toInt())
            c.restore()
        }
    }
}
