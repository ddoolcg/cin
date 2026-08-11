package com.lcg.base

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import com.hjq.toast.style.BlackToastStyle

/**
 * Toast Style
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
object MyToastStyle : BlackToastStyle() {
    override fun getTextColor(context: Context?): Int= -0x1
    override fun getTextSize(context: Context?): Float=24f
    override fun getHorizontalPadding(context: Context?): Int=24
    override fun getVerticalPadding(context: Context?): Int=12
    override fun getBackgroundDrawable(context: Context?): Drawable {
        val drawable = GradientDrawable()
        drawable.setColor(-0x67000000)
        drawable.cornerRadius = 5f
        return drawable
    }
}