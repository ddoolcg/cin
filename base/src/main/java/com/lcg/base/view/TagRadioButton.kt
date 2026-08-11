package com.lcg.base.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.Gravity
import android.widget.RadioButton

/**
 * 右上角带tag的RadioButton
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
@SuppressLint("AppCompatCustomView")
class TagRadioButton : RadioButton {
    private var tag: Drawable? = null

    constructor(context: Context?) : super(context)
    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    constructor(
        context: Context?,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes)

    fun setTagDrawable(drawable: Drawable?) {
        tag = drawable
    }

    override fun setChecked(checked: Boolean) {
        super.setChecked(checked)
        invalidate()
    }

    override fun onDraw(canvas: Canvas?) {
        if (canvas != null) {
            if (isChecked) {
                paint.color = currentHintTextColor
                //xxx 临时方案
                val bottom = if (gravity and Gravity.BOTTOM != 0) {
                    height.toFloat() - paddingBottom
                } else {
                    paddingTop + textSize
                }
                canvas.drawRect(
                    paddingLeft.toFloat(),
                    bottom - 14,
                    width - paddingEnd + 0f,
                    bottom,
                    paint
                )
                paint.color = currentTextColor
            }
        }
        super.onDraw(canvas)
        if (canvas != null) {
            tag?.let {
                canvas.save()
                canvas.translate(width - it.intrinsicWidth - 2f, 2f)
                it.setBounds(0, 0, it.intrinsicWidth, it.intrinsicHeight)
                it.draw(canvas)
                canvas.restore()
            }
        }
    }
}