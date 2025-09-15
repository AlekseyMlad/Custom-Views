package ru.netology.nmedia.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import ru.netology.nmedia.R
import ru.netology.nmedia.util.AndroidUtils
import kotlin.math.min
import kotlin.random.Random

sealed class ChartData(open val value: Float)
data class ValueData(override val value: Float) : ChartData(value)
data class EmptyData(override val value: Float) : ChartData(value)


class StatsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : View(context, attrs, defStyleAttr, defStyleRes) {
    private var radius = 0F
    private var center = PointF(0F, 0F)
    private var oval = RectF(0F, 0F, 0F, 0F)

    private var lineWidth = AndroidUtils.dp(context, 5F).toFloat()
    private var fontSize = AndroidUtils.dp(context, 40F).toFloat()
    private var colors = emptyList<Int>()

    var data: List<ChartData> = emptyList()
        set(value) {
            field = value
            invalidate()
        }


    init {
        context.withStyledAttributes(attrs, R.styleable.StatsView) {
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth)
            fontSize = getDimension(R.styleable.StatsView_fontSize, fontSize)
            val resId = getResourceId(R.styleable.StatsView_colors, 0)
            colors = resources.getIntArray(resId).toList()
        }
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = lineWidth
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = fontSize
    }
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = lineWidth
        color = Color.LTGRAY
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        radius = min(w, h) / 2F - lineWidth / 2
        center = PointF(w / 2F, h / 2F)
        oval = RectF(
            center.x - radius, center.y - radius,
            center.x + radius, center.y + radius,
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (data.isEmpty()) {
            return
        }

        canvas.drawCircle(center.x, center.y, radius, backgroundPaint)

        val totalValue = data.sumOf { it.value.toDouble() }.toFloat()
        if (totalValue <= 0F) {
            canvas.drawText(
                "0.00%",
                center.x,
                center.y + textPaint.textSize / 4,
                textPaint,
            )
            return
        }

        var startFrom = -90F
        var colorIndex = 0
        data.forEach { item ->
            val angle = (item.value / totalValue) * 360F
            if (item is ValueData) {
                paint.color = colors.getOrNull(colorIndex++) ?: randomColor()
                canvas.drawArc(oval, startFrom, angle, false, paint)
            }
            startFrom += angle
        }

        val firstItem = data.firstOrNull() // хз можно ли такой подход
        if (firstItem is ValueData) {
            paint.color = colors.firstOrNull() ?: randomColor()
            val angle = (firstItem.value / totalValue) * 360F
            canvas.drawArc(oval, -90F, angle * 0.05F, false, paint)
        }


        val filledValue = data.filterIsInstance<ValueData>().sumOf { it.value.toDouble() }.toFloat()
        val filledPercentage = (filledValue / totalValue) * 100F


        canvas.drawText(
            "%.2f%%".format(filledPercentage), 
            center.x,
            center.y + textPaint.textSize / 4,
            textPaint,
        )
    }

    private fun randomColor() = Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())
}