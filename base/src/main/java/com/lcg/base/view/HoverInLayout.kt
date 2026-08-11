package com.lcg.base.view

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout

class HoverInLayout : FrameLayout {
    private var onHoverIn: ((Boolean) -> Unit)? = null
    var hoverIn = false

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    override fun dispatchHoverEvent(event: MotionEvent?): Boolean {
        hoverIn =
            (event?.x ?: -1f) in 1f..width.toFloat() && (event?.y ?: -1f) in 1f..height.toFloat()
        onHoverIn?.invoke(hoverIn)
        return super.dispatchHoverEvent(event)
    }

    fun onHoverIn(isIn: (Boolean) -> Unit) {
        onHoverIn = isIn
    }
}
