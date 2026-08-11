package com.lcg.base.view

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.View
import android.widget.RadioGroup
import com.lcg.base.R


/**
 * Grid方式RadioGroup
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class GridRadioGroup : RadioGroup {
    var verticalSpace = 0
    var horizontalSpace = 0
    var numColumns = 0
    private var mWarpLineGroup = arrayListOf<WarpLine>()


    constructor(context: Context) : super(context) {
        init(context, null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context, attrs)
    }

    private fun init(context: Context, attrs: AttributeSet?) {
        val typedArray: TypedArray =
            context.obtainStyledAttributes(attrs, R.styleable.GridRadioGroup)
        verticalSpace =
            typedArray.getDimension(R.styleable.GridRadioGroup_verticalSpace, 0f).toInt()
        horizontalSpace =
            typedArray.getDimension(R.styleable.GridRadioGroup_horizontalSpace, 0f).toInt()
        numColumns = typedArray.getInteger(R.styleable.GridRadioGroup_numColumns, 0)
        typedArray.recycle()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val withMode = MeasureSpec.getMode(widthMeasureSpec)
        val withSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)
        var with = 0
        var height: Int
        val childCount = childCount
        if (numColumns > 0) {
            val i = (withSize - horizontalSpace * (numColumns - 1)) / numColumns
            measureChildren(MeasureSpec.makeMeasureSpec(i, MeasureSpec.EXACTLY), heightMeasureSpec)
        } else {
            measureChildren(widthMeasureSpec, heightMeasureSpec)
        }
        when (withMode) {
            MeasureSpec.EXACTLY -> with = withSize
            MeasureSpec.AT_MOST -> {
                var i = 0
                while (i < childCount) {
                    if (i != 0) {
                        with += horizontalSpace
                    }
                    with += getChildAt(i).measuredWidth
                    i++
                }
                with += paddingLeft + paddingRight
                with = if (with > withSize) withSize else with
            }
            MeasureSpec.UNSPECIFIED -> {
                var i = 0
                while (i < childCount) {
                    if (i != 0) {
                        with += horizontalSpace
                    }
                    with += getChildAt(i).measuredWidth
                    i++
                }
                with += paddingLeft + paddingRight
            }
            else -> with = withSize
        }
        //
        var warpLine = WarpLine()
        mWarpLineGroup.clear()
        for (i in 0 until childCount) {
            if (warpLine.lineWidth + getChildAt(i).measuredWidth + horizontalSpace > with) {
                if (warpLine.lineView.size == 0) {
                    warpLine.addView(getChildAt(i))
                    mWarpLineGroup.add(warpLine)
                    warpLine = WarpLine()
                } else {
                    mWarpLineGroup.add(warpLine)
                    warpLine = WarpLine()
                    warpLine.addView(getChildAt(i))
                }
            } else {
                warpLine.addView(getChildAt(i))
            }
        }
        if (warpLine.lineView.size > 0 && !mWarpLineGroup.contains(warpLine)) {
            mWarpLineGroup.add(warpLine)
        }
        //
        height = paddingTop + paddingBottom
        for (i in 0 until mWarpLineGroup.size) {
            if (i != 0) {
                height += verticalSpace
            }
            height += mWarpLineGroup[i].height
        }
        when (heightMode) {
            MeasureSpec.EXACTLY -> height = heightSize
            MeasureSpec.AT_MOST -> height = if (height > heightSize) heightSize else height
            MeasureSpec.UNSPECIFIED -> {
            }
            else -> {
            }
        }
        setMeasuredDimension(with, height)
    }

    override fun onLayout(changed: Boolean, l1: Int, t1: Int, r1: Int, b1: Int) {
        var t = paddingTop
        for (i in 0 until mWarpLineGroup.size) {
            var l = paddingLeft
            val warpLine = mWarpLineGroup[i]
            for (j in 0 until warpLine.lineView.size) {
                val view: View = warpLine.lineView[j]
                view.layout(l, t, l + view.measuredWidth, t + view.measuredHeight)
                l += view.measuredWidth + horizontalSpace
            }
            t += warpLine.height + verticalSpace
        }
    }

    /**
     * 用于存放一行子View
     */
    inner class WarpLine {
        val lineView = ArrayList<View>()

        /**
         * 当前行中所需要占用的宽度
         */
        var lineWidth: Int = paddingLeft + paddingRight

        /**
         * 该行View中所需要占用的最大高度
         */
        var height = 0

        fun addView(view: View) {
            if (lineView.isNotEmpty()) {
                lineWidth += horizontalSpace
            }
            val measuredHeight = view.measuredHeight
            val measuredWidth = view.measuredWidth
            height = if (height > measuredHeight) height else measuredHeight
            lineWidth += measuredWidth
            lineView.add(view)
        }
    }
}