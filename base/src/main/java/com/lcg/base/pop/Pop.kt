package com.lcg.base.pop

import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow

/**
 * Pop
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
abstract class Pop {
    protected val window by lazy {
        PopupWindow(
            null,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isOutsideTouchable = true
            isTouchable = true
        }
    }
    val isShowing: Boolean
        get() = window.isShowing

    abstract fun onCreate(anchor: View)

    /**显示*/
    open fun show(anchor: View) {
        if (isShowing) return
        //
        val width = anchor.width
        val height = anchor.height
        if (window.contentView == null) {
            onCreate(anchor)
        }
        //
        val a = IntArray(2)
        anchor.getLocationInWindow(a)
        val b = a[1] + height
        val h = if (1080 - b > a[1]) {
            1080 - b
        } else {
            a[1]
        }
        //
        val contentView = window.contentView
        var width1 = contentView.width
        var height1 = contentView.height
        if (width1 !in 1..1919 || height1 !in 1..h) {
            val widthMeasureSpec = if (width1 in 1..1919) {
                View.MeasureSpec.makeMeasureSpec(width1, View.MeasureSpec.EXACTLY)
            } else {
                View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.AT_MOST)
            }
            val heightMeasureSpec = if (width1 in 1..1919) {
                View.MeasureSpec.makeMeasureSpec(height1, View.MeasureSpec.EXACTLY)
            } else {
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.AT_MOST)
            }
            contentView.measure(widthMeasureSpec, heightMeasureSpec)
            width1 = contentView.measuredWidth
            height1 = contentView.measuredHeight
        }
        //
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val i = a[0] - (width1 - width) / 2
            if (a[1] >= height1) {
                window.showAtLocation(anchor, Gravity.NO_GRAVITY, i, a[1] - height1)
            } else {
                window.showAtLocation(anchor, Gravity.NO_GRAVITY, i, b + 10)
            }
        } else {//7.0以下的设备不管了
            window.showAsDropDown(anchor, 0, 0)
        }
        window.update(width1, height1)
    }

    /**隐藏*/
    open fun dismiss() {
        if (isShowing) {
            window.dismiss()
        }
    }
}