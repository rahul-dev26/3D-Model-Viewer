package dev.rahul.viewer.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import dev.rahul.viewer.model.ModelLabel

class LabelOverlayView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = density }
    private val boxes = mutableListOf<RectF>()
    private var labels = emptyList<ModelLabel>()

    fun update(newLabels: List<ModelLabel>) {
        labels = newLabels
        while (boxes.size < labels.size) boxes.add(RectF())
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (width == 0 || height == 0) return
        paint.textSize = minOf(12 * density, width / 19f)
        val rowHeight = paint.textSize * 1.45f
        labels.forEachIndexed { index, label ->
            val anchorX = width * label.x
            val anchorY = height * label.y
            val textWidth = paint.measureText(label.text) + 6 * density
            val onRight = anchorX < width / 2f
            val start = if (onRight) anchorX + 10 * density else anchorX - textWidth - 10 * density
            val left = start.coerceIn(0f, (width - textWidth).coerceAtLeast(0f))
            val box = boxes[index]
            // Try nearby rows above and below before allowing a collision.
            for (attempt in 0..labels.size * 2) {
                val offset = if (attempt % 2 == 0) attempt / 2 else -(attempt + 1) / 2
                val top =
                    (anchorY - rowHeight + offset * rowHeight).coerceIn(0f, height - rowHeight)
                box.set(left, top, left + textWidth, top + rowHeight)
                if ((0 until index).none { RectF.intersects(box, boxes[it]) }) break
            }
            paint.color = 0xFF83F8E1.toInt()
            canvas.drawLine(
                anchorX,
                anchorY,
                if (onRight) box.left else box.right,
                box.centerY(),
                paint,
            )
            canvas.drawCircle(anchorX, anchorY, 2 * density, paint)
            paint.color = 0xE0091527.toInt()
            canvas.drawRoundRect(box, 3 * density, 3 * density, paint)
            paint.color = Color.WHITE
            val baseline = box.centerY() - (paint.ascent() + paint.descent()) / 2
            canvas.drawText(label.text, left + 3 * density, baseline, paint)
        }
    }
}
