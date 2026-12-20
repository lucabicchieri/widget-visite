package com.lucabicchieri.widgetvisite

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/** Disegna l'istogramma delle 24 ore, con il picco evidenziato. */
object Chart {
    private const val W = 720
    private const val H = 200
    private const val BARS_H = 156f

    fun draw(hours: IntArray?, color: Int, currentHour: Int): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val gap = 6f
        val barW = (W - gap * 23) / 24f
        val data = hours ?: IntArray(24)
        var max = 0
        var peak = -1
        for (h in 0..minOf(currentHour, 23)) {
            if (data[h] > max) { max = data[h]; peak = h }
        }

        for (h in 0 until 24) {
            val x = h * (barW + gap)
            val future = h > currentHour
            val v = data[h]
            val bh = if (future || max == 0) 8f else maxOf(8f, v.toFloat() / max * BARS_H)
            paint.color = color
            paint.alpha = when {
                future -> 46
                h == peak -> 255
                else -> 128
            }
            c.drawRoundRect(RectF(x, BARS_H - bh, x + barW, BARS_H), 5f, 5f, paint)
        }

        paint.alpha = 255
        paint.color = 0xFF8B929C.toInt()
        paint.textSize = 30f
        val labels = listOf(0, 6, 12, 18)
        for (l in labels) {
            val x = l * (barW + gap)
            paint.textAlign = Paint.Align.LEFT
            c.drawText(l.toString(), x, H - 6f, paint)
        }
        paint.textAlign = Paint.Align.RIGHT
        c.drawText("24", W.toFloat(), H - 6f, paint)
        return bmp
    }

    fun peakHour(hours: IntArray, currentHour: Int): Int {
        var max = 0
        var peak = -1
        for (h in 0..minOf(currentHour, 23)) {
            if (hours[h] > max) { max = hours[h]; peak = h }
        }
        return peak
    }
}
