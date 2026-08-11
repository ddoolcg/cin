package com.lcg.base.view

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Rect
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.RelativeLayout
import androidx.recyclerview.widget.RecyclerView
import com.lcg.base.R
import kotlin.math.min

/**
 * Hover 放大
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2018/12/24 14:00
 */
class HoverScaleLayout : RelativeLayout {
    private var wRatio = 0
    private var hRatio = 0
    private var scaleToX = 1f
    private var scaleToY = 1f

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
            val a: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.HoverLayout)
            a.getString(R.styleable.HoverLayout_ratio)?.let {
                val split = it.split(":")
                try {
                    wRatio = split[0].toInt()
                    hRatio = split[1].toInt()
                } catch (e: Exception) {
                }
            }
            a.recycle()
        }
        isFocusable = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var hMeasureSpec = heightMeasureSpec
        val withMode = MeasureSpec.getMode(widthMeasureSpec)
        if (withMode == MeasureSpec.EXACTLY && hRatio != 0 && wRatio != 0) {
            val withSize = MeasureSpec.getSize(widthMeasureSpec)
            val h = withSize * hRatio / wRatio
            hMeasureSpec = MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
        }
        super.onMeasure(widthMeasureSpec, hMeasureSpec)
        if (scaleToX == 1f && scaleToY == 1f) {
            scaleToX =
                (measuredWidth + 2f * min(paddingLeft, paddingRight)) / measuredWidth
            scaleToY =
                (measuredHeight + 2f * min(paddingBottom, paddingTop)) / measuredHeight
        }
    }

    override fun onHoverEvent(event: MotionEvent?): Boolean {
        val onHoverEvent = super.onHoverEvent(event)
        if (scaleToX == 1f && scaleToY == 1f) return onHoverEvent
        //
        when (event?.action) {
            MotionEvent.ACTION_HOVER_ENTER -> {
                if (parent !is RecyclerView) bringToFront()
                change()
            }
            MotionEvent.ACTION_HOVER_EXIT -> {
                change()
            }
        }
        return onHoverEvent
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        if (gainFocus && parent !is RecyclerView) bringToFront()
        change()
    }

    private fun change() {
        if (scaleToX != 1f || scaleToY != 1f) {
            if (isHovered || isFocused) {
                scaleX = scaleToX
                scaleY = scaleToY
            } else {
                scaleX = 1.0f
                scaleY = 1.0f
            }
        }
    }
}
