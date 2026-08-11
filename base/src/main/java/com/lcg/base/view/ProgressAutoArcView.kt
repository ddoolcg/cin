package com.lcg.base.view

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import com.lcg.base.R
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sin

/**
 * 圆弧进度
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ProgressAutoArcView : View {
    var thumb: Drawable? = null
        set(value) {
            field = value
            value?.let {
                val w = it.intrinsicWidth / 2
                val h = it.intrinsicHeight / 2
                it.setBounds(w * -1, h * -1, w, h)
            }
            invalidate()
        }
    var progress = 0
        set(value) {
            field = value
            invalidate()
        }
    var max = Int.MAX_VALUE
        set(value) {
            field = value
            invalidate()
        }

    /**进度条的高度*/
    private var progressHeight = 30f
    private val mRectF = RectF()
    private val backgroundPaint by lazy {
        Paint().apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = progressHeight
            color = -0xd0d0e
            isAntiAlias = true
        }
    }
    private val pointPaint by lazy {
        Paint().apply {
            strokeCap = Paint.Cap.ROUND
            strokeWidth = progressHeight / 3
            color = -0xcccd
            isAntiAlias = true
        }
    }
    private val progressPaint by lazy {
        Paint().apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = progressHeight
            color = -0x2400
            isAntiAlias = true
        }
    }
    private var startAngle = 180f
    private var sweepAngle = 0f

    /**圆心位置*/
    private var radiusX = 0f
    private var radiusY = 0f

    /**半径*/
    private var radius = 0f

    constructor(context: Context) : super(context) {
        init(context, null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init(context, attrs)
    }

    private fun init(context: Context, attrs: AttributeSet?) {
        val typedArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.ProgressAutoArcView)
        thumb = typedArray.getDrawable(R.styleable.ProgressAutoArcView_thumb)
        max = typedArray.getInteger(R.styleable.ProgressAutoArcView_max, Int.MAX_VALUE)
        progress = typedArray.getInteger(R.styleable.ProgressAutoArcView_progress, 0)
        progressHeight =
            typedArray.getInteger(R.styleable.ProgressAutoArcView_progressHeight, 30).toFloat()
        typedArray.recycle()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val fl = progressHeight / 2
        mRectF.top = fl + 5f
        mRectF.left = fl + 5f
        mRectF.right = measuredWidth - fl - 5f
        mRectF.bottom = mRectF.right
        /*圆*/
        radiusX = (mRectF.right + mRectF.left) / 2
        radiusY = (mRectF.bottom + mRectF.top) / 2
        radius = (mRectF.right - mRectF.left) / 2
        //
        val height = measuredHeight - progressHeight - 5f
        when {
            radius > height -> {//小于180度
                val d = atan(radius.toDouble() / height) * 360.0 / Math.PI - 90
                startAngle = (180f + d).toFloat()
                sweepAngle = (180f - d * 2).toFloat()
            }
            height - radius < radius -> {//大于180度
                val d = asin((height - radius).toDouble() / radius) * 180.0 / Math.PI
                startAngle = (180f - d).toFloat()
                sweepAngle = (180f + d * 2).toFloat()
            }
            else -> {//圆
                startAngle = 90f
                sweepAngle = 360f
            }
        }
    }

    override fun draw(canvas: Canvas?) {
        super.draw(canvas)
        canvas?.let {
            it.drawArc(mRectF, startAngle, sweepAngle, false, backgroundPaint)//最大进度
            if (max == Int.MAX_VALUE) return//最大进度为2147483647时只话最大进度
            val (x, y) = getPoint(sweepAngle)
            it.drawPoint(x, y, pointPaint)//红点
            val progressAngle =
                if (progress < max) sweepAngle * progress / max else sweepAngle//进度角度
            it.drawArc(mRectF, startAngle, progressAngle, false, progressPaint)//当前进度
            thumb?.let { drawable ->
                val (x1, y1) = getPoint(progressAngle)
                val saveCount = canvas.save()
                it.translate(x1, y1)
                drawable.draw(it)
                it.restoreToCount(saveCount)
            }//thumb
        }
    }

    private fun getPoint(angle: Float): Pair<Float, Float> {
        val a = (startAngle + angle - 180) * Math.PI / 180.0 //水平角度
        return (radiusX - radius * cos(a)).toFloat() to (radiusY - radius * sin(a)).toFloat()
    }
}