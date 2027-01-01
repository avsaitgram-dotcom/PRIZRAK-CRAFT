package com.tungsten.fcl.ui.main

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.*
import com.tungsten.fcl.R
import kotlin.random.Random

/** Главное меню PRIZRAK CRAFT поверх главной страницы FCL. */
class PrizrakMenuView(context: Context, private val action: (String) -> Unit) : FrameLayout(context) {
    private val dp = resources.displayMetrics.density
    private fun px(v: Int) = (v * dp).toInt()

    init {
        isClickable = true
        addView(SaturnView(context), LayoutParams(-1, -1))
        val column = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val head = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        head.addView(image(R.drawable.prizrak_ghost), LinearLayout.LayoutParams(px(70), px(65)))
        head.addView(image(R.drawable.prizrak_title).apply { contentDescription = "PRIZRAK CRAFT" },
            LinearLayout.LayoutParams(px(170), px(65)))
        column.addView(head)
        listOf("PLAY" to "▶", "VERSIONS" to "◆", "MODS" to "✚", "SETTINGS" to "⚙").forEachIndexed { i, (name, icon) ->
            val b = button("$icon    $name", name, 18f)
            column.addView(b, LinearLayout.LayoutParams(px(230), 0, 1f).apply { topMargin = px(8) })
            b.alpha = 0f
            b.translationX = -px(260).toFloat()
            b.animate().alpha(1f).translationX(0f).setStartDelay(150L * i + 200).setDuration(500).start()
        }
        addView(column, LayoutParams(px(250), -1).apply { setMargins(px(20), px(10), 0, px(16)) })
        addView(button("Аккаунт", "ACCOUNT", 14f), LayoutParams(px(110), px(40), Gravity.TOP or Gravity.END)
            .apply { setMargins(0, px(12), px(72), 0) })
        // Открывает обычный экран FCL (управление, сеть и прочее)
        addView(button("≡", "CLASSIC", 20f), LayoutParams(px(48), px(40), Gravity.TOP or Gravity.END)
            .apply { setMargins(0, px(12), px(12), 0) })
    }

    fun setShown(show: Boolean) {
        if (show == (visibility == View.VISIBLE)) return
        visibility = if (show) View.VISIBLE else View.GONE
        if (show) { alpha = 0f; animate().alpha(1f).setDuration(350).start() }
    }

    private fun image(res: Int) = ImageView(context).apply { setImageResource(res) }

    private fun metal(pressed: Boolean) = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        if (pressed) intArrayOf(0xFFE8ECF4.toInt(), 0xFF7C8496.toInt())
        else intArrayOf(0xE63A3F4C.toInt(), 0xE60C0E14.toInt())
    ).apply {
        cornerRadius = 10 * dp
        setStroke(px(2), if (pressed) Color.WHITE else 0xFFAEB6C8.toInt())
    }

    private fun button(label: String, id: String, size: Float) = TextView(context).apply {
        text = label
        textSize = size
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        setShadowLayer(12f, 0f, 0f, 0xFFBFD4FF.toInt())
        gravity = Gravity.CENTER
        background = metal(false)
        setOnTouchListener { v, e ->
            val down = e.action == MotionEvent.ACTION_DOWN
            if (down || e.action == MotionEvent.ACTION_UP || e.action == MotionEvent.ACTION_CANCEL) {
                v.background = metal(down)
                v.animate().scaleX(if (down) 1.06f else 1f).scaleY(if (down) 1.06f else 1f).setDuration(120).start()
            }
            false
        }
        setOnClickListener { if (id == "CLASSIC") setShownFromButton() else action(id) }
    }

    private fun setShownFromButton() = setShown(false)

    /** Сатурн: вращающаяся полосатая сфера, кольца и звёзды. */
    private class SaturnView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val stars = List(140) { Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat()) }
        private var phase = 0f
        private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 40000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { phase = it.animatedValue as Float; invalidate() }
        }
        private val surface: Bitmap = Bitmap.createBitmap(512, 256, Bitmap.Config.ARGB_8888).also { b ->
            val c = Canvas(b)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            val r = Random(7)
            var y = 0f
            while (y < 256f) {
                val g = 45 + r.nextInt(110)
                p.color = Color.rgb(g, g + 3, g + 12)
                val h = 4f + r.nextInt(18)
                c.drawRect(0f, y, 512f, y + h, p)
                y += h
            }
            repeat(90) {
                p.color = Color.argb(60, 230, 235, 250)
                val x = r.nextFloat() * 440
                val top = r.nextFloat() * 250
                c.drawOval(x, top, x + 20 + r.nextInt(50), top + 3 + r.nextInt(6), p)
            }
        }
        private val shader = BitmapShader(surface, Shader.TileMode.REPEAT, Shader.TileMode.CLAMP)
        private val matrix2 = Matrix()

        override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
        override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }
        override fun onVisibilityAggregated(isVisible: Boolean) {
            super.onVisibilityAggregated(isVisible)
            if (isVisible) anim.resume() else anim.pause()
        }

        private fun rings(c: Canvas, cx: Float, cy: Float, r: Float, front: Boolean) {
            paint.shader = null
            paint.style = Paint.Style.STROKE
            for (i in 0 until 14) {
                val w = r * (1.35f + i * 0.055f)
                paint.strokeWidth = r * 0.035f
                paint.color = Color.argb(if (i == 8) 30 else 80 + (i * 37) % 120, 200, 208, 228)
                c.drawArc(cx - w, cy - w * 0.27f, cx + w, cy + w * 0.27f, if (front) 0f else 180f, 180f, false, paint)
            }
            paint.style = Paint.Style.FILL
        }

        override fun onDraw(c: Canvas) {
            c.drawColor(Color.BLACK)
            paint.shader = null
            for ((x, y, s) in stars) {
                val tw = kotlin.math.sin((phase * 40 + s * 6) * 1.7f)
                paint.color = Color.argb((130 + 110 * tw).toInt(), 235, 240, 255)
                c.drawCircle(x * width, y * height, (0.5f + s) * resources.displayMetrics.density, paint)
            }
            val cx = width * 0.68f
            val cy = height * 0.55f
            val r = height * 0.30f
            paint.shader = RadialGradient(cx, cy, r * 1.5f, intArrayOf(0x66AFC6FF, 0), floatArrayOf(0.6f, 1f), Shader.TileMode.CLAMP)
            c.drawCircle(cx, cy, r * 1.5f, paint)
            c.save()
            c.rotate(-18f, cx, cy)
            rings(c, cx, cy, r, false)
            matrix2.setScale(r * 4 / 512f, r * 2 / 256f)
            matrix2.postTranslate(cx - r + phase * r * 4, cy - r)
            shader.setLocalMatrix(matrix2)
            paint.color = Color.WHITE
            paint.shader = shader
            c.drawCircle(cx, cy, r, paint)
            paint.shader = RadialGradient(cx + r * 0.45f, cy - r * 0.45f, r * 1.7f,
                intArrayOf(0x33FFFFFF, 0x55000000, 0xF5000000.toInt()), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
            c.drawCircle(cx, cy, r, paint)
            rings(c, cx, cy, r, true)
            c.restore()
        }
    }
}
