package com.lcg.base.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.lcg.base.R

/**
 * 层级展现图
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class HierarchyBarView : View {
    private var level: Int = 1
    private var point: Float = 25f
    private var lineDraw: Int = -1
    private val paint = Paint().apply {
        isAntiAlias = true
        color = -0xb5b5b6
        strokeWidth = 2f
        pathEffect = DashPathEffect(floatArrayOf(3f, 2f), 0f)
    }

    constructor(ctx: Context) : super(ctx) {
        init(null)
    }

    constructor(ctx: Context, attrs: AttributeSet?) : this(ctx, attrs, 0) {
        init(attrs)
    }

    constructor(ctx: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        ctx,
        attrs,
        defStyleAttr
    ) {
        init(attrs)
    }

    private fun init(attrs: AttributeSet?) {
        if (attrs != null) {
            val a =
                context.obtainStyledAttributes(attrs, R.styleable.HierarchyBarView)
            level = a.getInt(R.styleable.HierarchyBarView_level, 1)
            lineDraw = a.getInt(R.styleable.HierarchyBarView_lineDraw, -1)
            a.recycle()
        }
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    fun setLevel(level: Int) {
        this.level = level
        requestLayout()
        invalidate()
    }

    fun setLineDraw(lineDraw: Int) {
        this.lineDraw = lineDraw
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMS = MeasureSpec.makeMeasureSpec(25 + level * 30, MeasureSpec.EXACTLY)
        super.onMeasure(widthMS, heightMeasureSpec)
    }

    override fun onDraw(canvas: Canvas?) {
        if (canvas == null) return
        val height = height.toFloat()
        paint.strokeWidth = 2f
        repeat(level + 1) {
            if ((lineDraw and (1 shl it)) != 0) {
                var start = 0f
                var end = height
                if (it == level - 1) {
                    start = point
                } else if (it == level) {
                    end = point
                }
                val index = if (it == level) level - 1 else it
                if (index == 0) {
                    canvas.drawLine(28f, start, 28f, end, paint)
                } else {
                    val fl = 45f + 30 * index
                    canvas.drawLine(fl, start, fl, end, paint)
                }
            }
        }
        if (lineDraw != 0) {
            val fl = if (level == 1) {
                28f
            } else {
                15f + 30 * level
            }
            paint.strokeWidth = 0f
            canvas.drawOval(fl - 4, point - 4, fl + 4, point + 4, paint)
        }
    }
}