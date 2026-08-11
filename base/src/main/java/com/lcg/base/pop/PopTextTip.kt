package com.lcg.base.pop

import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import android.widget.TextView
import com.lcg.mylibrary.utils.UIUtils

/**
 * Pop
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class PopTextTip {
    private val window by lazy {
        PopupWindow(
            null,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isOutsideTouchable = false
            isTouchable = false
            isFocusable = false
        }
    }
    val isShowing: Boolean
        get() = window.isShowing

    /**显示*/
    fun show(anchor: View, tip: CharSequence) {
        if (tip.isEmpty()) return
        //
        if (!isShowing) {
            if (window.contentView == null) {
                window.contentView = TextView(UIUtils.getContext()).apply {
                    setPadding(5, 5, 5, 5)
                    setBackgroundColor(-0x55000000)
                    setTextColor(-1)
                    textSize = 12f
                    gravity = Gravity.CENTER
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                window.showAtLocation(anchor, Gravity.NO_GRAVITY, 0, 0)
            } else {//7.0以下的设备不管了
                window.showAsDropDown(anchor, 0, 0)
            }
        }
        //
        (window.contentView as TextView).let {
            it.text = tip
            //位置和大小
            val a = IntArray(2)
            anchor.getLocationInWindow(a)
            val width = anchor.width
            it.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(Int.MAX_VALUE shr 2, View.MeasureSpec.AT_MOST)
            )
            val measuredWidth = it.measuredWidth
            val measuredHeight = it.measuredHeight
            window.update(
                a[0] - (measuredWidth - width) / 2,
                a[1] - measuredHeight,
                measuredWidth,
                measuredHeight
            )
        }
    }

    /**隐藏*/
    fun dismiss() {
        if (isShowing) {
            window.dismiss()
        }
    }
}