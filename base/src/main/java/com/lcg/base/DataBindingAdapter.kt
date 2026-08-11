package com.lcg.base

import android.content.Context
import android.os.SystemClock
import android.text.method.LinkMovementMethod
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.databinding.BindingAdapter
import androidx.databinding.BindingConversion
import androidx.databinding.BindingMethod
import androidx.databinding.BindingMethods
import com.bumptech.glide.Glide
import com.lcg.base.view.HierarchyBarView
import com.lcg.base.view.ProgressAutoArcView
import com.lcg.base.view.ProgressCircleView
import com.lcg.mylibrary.utils.UIUtils
import java.text.SimpleDateFormat
import java.util.*


/**
 * DataBindingAdapter
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2017/7/14 19:29
 */
@BindingMethods(
    BindingMethod(type = HierarchyBarView::class, attribute = "level", method = "setLevel"),
    BindingMethod(type = HierarchyBarView::class, attribute = "lineDraw", method = "setLineDraw"),
    BindingMethod(
        type = ProgressAutoArcView::class,
        attribute = "progress",
        method = "setProgress"
    ),
    BindingMethod(type = ProgressAutoArcView::class, attribute = "max", method = "setMax"),
)
object DataBindingAdapter {
    @BindingAdapter("progress")
    @JvmStatic
    fun setProgress(pa: ProgressCircleView, progress: Int) {
        pa.setProgress(progress.toFloat(), false)
    }

    @BindingAdapter("img")
    @JvmStatic
    fun loadIcon(iv: ImageView, icon: String?) {
        Glide.with(iv.context).load(icon).dontAnimate().placeholder(R.drawable.ic_img_init).into(iv)
    }

    @BindingAdapter(value = ["gif", "play"], requireAll = false)
    @JvmStatic
    fun loadGif(iv: ImageView, icon: String?, play: Boolean?) {
        if (!icon.isNullOrEmpty()) {
            if (play == true) {
                Glide.with(iv.context).asGif().load(icon).into(iv)
            } else {
                Glide.with(iv.context).asBitmap().load(icon).into(iv)
            }
        }
    }

    /*-----------点击事件 start------------------------*/
    var lastClickViewHashCode: Int? = null
    var lastClickTime = 0L

    @BindingAdapter("android:onClick")
    @JvmStatic
    fun setOnClick(view: View, listener: View.OnClickListener?) {
        if (listener != null)
            view.setOnClickListener {
                val t = SystemClock.elapsedRealtime()
                if (view is CompoundButton || lastClickViewHashCode != it.hashCode() || t - lastClickTime > 300) {
                    listener.onClick(view)
                    lastClickTime = t
                } else {
                    UIUtils.showToastSafe("您点击太频繁了")
                }
                lastClickViewHashCode = view.hashCode()
            }
    }

    /*-----------点击事件 end------------------------*/
    @BindingAdapter("linkEnable")
    @JvmStatic
    fun textLink(tv: TextView, enable: Boolean) {
        if (enable) {
            tv.movementMethod = LinkMovementMethod.getInstance()
        } else {
            tv.movementMethod = null
        }
    }

    @BindingAdapter("focus")
    @JvmStatic
    fun editTextFocus(v: EditText, focus: Boolean) {
        if (focus) {
            v.requestFocus()
            val imm = v.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    @BindingAdapter("focus")
    @JvmStatic
    fun btnFocus(btn: Button, focus: Boolean) {
        if (focus) {
            btn.isFocusable = true
            btn.isFocusableInTouchMode = true
            btn.requestFocus()
            btn.requestFocusFromTouch()
        }
    }

    @BindingConversion
    @JvmStatic
    fun convertDate(date: Date?): String {
        return if (date == null) {
            "未知"
        } else {
            sdf.format(date)
        }
    }

    private val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm")
}
