package com.tungsten.fcl.control

import android.app.Activity
import android.graphics.*
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import com.tungsten.fcl.R

/** Экран загрузки PRIZRAK CRAFT поверх игры, пока она не загрузит ресурсы. */
object PrizrakSplash {
    private var view: View? = null

    @JvmStatic
    fun show(activity: Activity) {
        val v = SplashView(activity)
        v.isClickable = true
        v.setOnClickListener { hide(v) } // касание убирает, чтобы видеть игру
        activity.addContentView(v, ViewGroup.LayoutParams(-1, -1))
        v.postDelayed({ hide(v) }, 180000)
        view = v
    }

    @JvmStatic
    fun onLog(log: String) {
        val v = view ?: return
        if (log.contains("Sound engine started")) v.post { hide(v) }
    }

    private fun hide(v: View) {
        (v.parent as? ViewGroup)?.removeView(v)
        if (view === v) view = null
    }

    private class SplashView(activity: Activity) : View(activity) {
        private val image = BitmapFactory.decodeResource(resources, R.drawable.prizrak_loading)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val matrix2 = Matrix()

        override fun onDraw(canvas: Canvas) {
            canvas.drawColor(Color.BLACK)
            val k = maxOf(width.toFloat() / image.width, height.toFloat() / image.height)
            matrix2.setScale(k, k)
            matrix2.postTranslate((width - image.width * k) / 2, (height - image.height * k) / 2)
            canvas.save()
            canvas.concat(matrix2)
            canvas.drawBitmap(image, 0f, 0f, paint)
            // бегущий огонёк в полосе загрузки
            val x = 540f + (SystemClock.uptimeMillis() % 1800) / 1800f * 440f
            paint.color = 0xFFC9B6FF.toInt()
            canvas.drawRoundRect(x, 709f, x + 150f, 719f, 5f, 5f, paint)
            paint.color = Color.WHITE
            canvas.restore()
            postInvalidateOnAnimation()
        }
    }
}
