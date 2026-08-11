package com.lcg.base.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.widget.ImageView
import com.lcg.base.R

/**
 * 圆角容器
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2018/12/24 14:00
 */
@SuppressLint("AppCompatCustomView")
class RectImageView : ImageView {
    private val helper = RectHelper(this)
    private var wRatio = 0
    private var hRatio = 0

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
        setLayerType(LAYER_TYPE_SOFTWARE, null) //圆角显示兼容的问题
        helper.init(context, attrs)
        if (attrs != null) {
            context.obtainStyledAttributes(attrs, R.styleable.HoverLayout).let {
                it.getString(R.styleable.HoverLayout_ratio)?.let {
                    val split = it.split(":")
                    try {
                        wRatio = split[0].toInt()
                        hRatio = split[1].toInt()
                    } catch (e: Exception) {
                    }
                }
                it.recycle()
            }
        }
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
        helper.onMeasured()
    }

    override fun draw(canvas: Canvas) {
        helper.draw(canvas) {
            super.draw(canvas)
        }
    }
}
