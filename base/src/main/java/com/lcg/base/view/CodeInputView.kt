package com.lcg.base.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.text.InputFilter
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.inputmethod.InputMethodManager
import android.widget.EditText

/**
 * 验证码输入View
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
@SuppressLint("AppCompatCustomView")
class CodeInputView : EditText {
    private val rect by lazy { RectF(0f, 0f, textSize * 2, textSize * 2) }
    private val rectPaint by lazy { Paint().apply { style = Paint.Style.STROKE } }
    private val rectText = Rect()

    /**输入完成*/
    var onFinish: ((String) -> Unit)? = null

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    init {
        isLongClickable = false
        setBackgroundColor(0)
        isCursorVisible = false // 不显示光标
        maxLines = 1
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val max = getMaxLength()
        val size = textSize
        val widthMS = MeasureSpec.makeMeasureSpec(
            (size * 2 * max + size * (max - 1) + 4).toInt(),
            MeasureSpec.EXACTLY
        )
        val heightMS = MeasureSpec.makeMeasureSpec((size * 2 + 4).toInt(), MeasureSpec.EXACTLY)
        super.onMeasure(widthMS, heightMS)
    }

    private fun getMaxLength(): Int {
        val lengthFilter =
            filters.firstOrNull { it is InputFilter.LengthFilter } as? InputFilter.LengthFilter
        return lengthFilter?.max ?: 4
    }

    override fun onDraw(canvas: Canvas?) {
        if (canvas == null) return
        val textColor = textColors.defaultColor
        val hintTextColors = hintTextColors.defaultColor
        val maxLength = getMaxLength()
        val length = editableText.length
        val dx = textSize * 3
        //
        val count = canvas.saveCount
        canvas.save()
        canvas.translate(2f, 2f)
        repeat(maxLength) {
            if (it < length) {
                rectPaint.color = textColor
                rectPaint.strokeWidth = 4F
            } else {
                rectPaint.color = hintTextColors
                rectPaint.strokeWidth = 2F
            }
            canvas.drawRoundRect(rect, 15f, 15f, rectPaint)
            // 移动画布
            canvas.save()
            canvas.translate(dx, 0f)
        }
        canvas.restoreToCount(count)
        //
        val count1 = canvas.saveCount
        canvas.save()
        canvas.translate(2f, 2f)
        paint.color = textColor
        repeat(length) {
            val text = editableText[it].toString()
            paint.getTextBounds(text, 0, 1, rectText)
            val x = dx * it + +rect.width() / 2 - rectText.centerX()
            val y = (rectText.height() + rect.height()) / 2
            canvas.drawText(text, x, y, paint)
        }
        canvas.restoreToCount(count1)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        val onTouchEvent = super.onTouchEvent(event)
        setSelection(text?.length ?: 0)
        return onTouchEvent
    }

    override fun onTextChanged(
        text: CharSequence?,
        start: Int,
        lengthBefore: Int,
        lengthAfter: Int
    ) {
        if (getMaxLength() == text?.length) {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            onFinish?.invoke(text.toString())
        }
    }
}