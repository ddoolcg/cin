package com.lcg.base.view

import android.content.Context
import android.content.res.TypedArray
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.lcg.base.R
import kotlin.math.min

/**
 * 圆角
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class RectHelper(private val view: View) {
    private val width: Int
        get() = view.width
    private val height: Int
        get() = view.height

    //
    val path = Path()
    private val roundPaint: Paint = Paint()
    private val imagePaint: Paint = Paint()
    private val rectF = RectF()
    private var topLeft = 0f
    private var topRight = 0f
    private var bottomLeft = 0f
    private var bottomRight = 0f
    var half = false
    fun init(context: Context, attrs: AttributeSet?) {
        roundPaint.color = Color.WHITE
        roundPaint.isAntiAlias = true
        roundPaint.style = Paint.Style.FILL_AND_STROKE
        roundPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        imagePaint.isAntiAlias = true
        imagePaint.xfermode = null
        //
        val typedArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.Rect)
        when {
            typedArray.hasValue(R.styleable.Rect_half) -> {
                half = typedArray.getBoolean(R.styleable.Rect_half, false)
            }
            typedArray.hasValue(R.styleable.Rect_rect) -> {
                topLeft = typedArray.getDimension(R.styleable.Rect_rect, 0f)
                topRight = topLeft
                bottomLeft = topLeft
                bottomRight = topLeft
            }
            else -> {
                topLeft = typedArray.getDimension(R.styleable.Rect_topLeft, 0f)
                topRight = typedArray.getDimension(R.styleable.Rect_topRight, 0f)
                bottomLeft = typedArray.getDimension(R.styleable.Rect_bottomLeft, 0f)
                bottomRight = typedArray.getDimension(R.styleable.Rect_bottomRight, 0f)
            }
        }
        typedArray.recycle()
    }

    fun onMeasured() {
        val w = view.measuredWidth.toFloat()
        val h = view.measuredHeight.toFloat()
        if (half) {
            topLeft = min(w, h) / 2
            topRight = topLeft
            bottomLeft = topLeft
            bottomRight = topLeft
        }
        rectF.left = 0f
        rectF.top = 0f
        rectF.right = w
        rectF.bottom = h
    }

    /**子的drawable，画出4个圆角*/
    fun drawChildren(canvas: Canvas, superCall: () -> Unit) {
        canvas.saveLayer(rectF, imagePaint, Canvas.ALL_SAVE_FLAG)
        superCall()
        drawRect(canvas, roundPaint)
        canvas.restore()
    }

    /**自己的drawable*/
    fun draw(canvas: Canvas, superCall: () -> Unit) {
        canvas.saveLayer(rectF, imagePaint, Canvas.ALL_SAVE_FLAG)
        superCall()
        drawRect(canvas, roundPaint)
        canvas.restore()
    }

    private fun drawRect(canvas: Canvas, paint: Paint) {
        drawTopLeft(canvas, paint)
        drawTopRight(canvas, paint)
        drawBottomLeft(canvas, paint)
        drawBottomRight(canvas, paint)
    }

    private fun drawTopLeft(canvas: Canvas, paint: Paint) {
        path.reset()
        path.moveTo(0f, topLeft)
        path.lineTo(0f, 0f)
        path.lineTo(topLeft, 0f)
        path.arcTo(RectF(0f, 0f, topLeft * 2, topLeft * 2), -90f, -90f)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawTopRight(canvas: Canvas, paint: Paint) {
        val width = width.toFloat()
        path.reset()
        path.moveTo((width - topRight), 0f)
        path.lineTo(width, 0f)
        path.lineTo(width, topRight)
        path.arcTo(RectF((width - 2 * topRight), 0f, width, topRight * 2), 0f, -90f)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawBottomLeft(canvas: Canvas, paint: Paint) {
        val height = height.toFloat()
        path.reset()
        path.moveTo(0f, (height - bottomLeft))
        path.lineTo(0f, height)
        path.lineTo(bottomLeft, height)
        path.arcTo(RectF(0f, (height - 2 * bottomLeft), bottomLeft * 2, height), 90f, 90f)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawBottomRight(canvas: Canvas, paint: Paint) {
        val height = height.toFloat()
        val width = width.toFloat()
        path.reset()
        path.moveTo((width - bottomRight), height)
        path.lineTo(width, height)
        path.lineTo(width, (height - bottomRight))
        path.arcTo(
            RectF((width - 2 * bottomRight), (height - 2 * bottomRight), width, height),
            0f,
            90f
        )
        path.close()
        canvas.drawPath(path, paint)
    }
}