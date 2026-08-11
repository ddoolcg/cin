package com.lcg.base.view

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.TextView
import com.lcg.base.R
import com.lcg.base.pop.PopTextTip

/**
 * 单行TextView超宽 显示更多
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2018/12/24 14:00
 */
@SuppressLint("AppCompatCustomView")
class HoverMoreTextView : TextView {
    private val pop by lazy {
        PopTextTip()
    }
    var tip = ""

    constructor(context: Context) : super(context) {
        init(null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init(attrs)
    }

    private fun init(attrs: AttributeSet?) {
        if (attrs != null) {
            val a: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.HoverMoreTextView)
            tip = a.getString(R.styleable.HoverMoreTextView_tip) ?: ""
            a.recycle()
        }
    }

    override fun onHoverEvent(event: MotionEvent?): Boolean {
        when (event?.action) {
            MotionEvent.ACTION_HOVER_ENTER -> {
                if (layout.getEllipsisCount(lineCount - 1) == 0)
                    return super.onHoverEvent(event)
                pop.show(this@HoverMoreTextView, tip.ifEmpty { text })
            }
            MotionEvent.ACTION_HOVER_EXIT -> {
                pop.dismiss()
            }
        }
        return super.onHoverEvent(event)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        pop.dismiss()
    }
}
