package com.lcg.base.view

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.widget.RelativeLayout


/**
 * 圆角容器,嵌套层级太多还是会有问题
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2018/12/24 14:00
 */
class RectRelativeLayout : RelativeLayout {
    private val helper = RectHelper(this)

    constructor(context: Context) : super(context) {
        helper.init(context, null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        helper.init(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        helper.init(context, attrs)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        helper.onMeasured()
    }

    override fun draw(canvas: Canvas) {
        helper.draw(canvas) {
            super.draw(canvas)
        }
    }
}
