package com.lcg.ycjy

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.databinding.BindingAdapter
import androidx.databinding.BindingConversion
import androidx.databinding.BindingMethod
import androidx.databinding.BindingMethods
import com.bumptech.glide.Glide
import com.lcg.base.thread
import com.lcg.base.ui

/**
 * DataBindingAdapter
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2017/7/14 19:29
 */
@BindingMethods(
    BindingMethod(
        type = ProgressBar::class,
        attribute = "android:max",
        method = "setMax"
    ),
    BindingMethod(
        type = TextView::class,
        attribute = "android:drawableTint",
        method = "setCompoundDrawableTintList"
    ),
    BindingMethod(
        type = TextView::class,
        attribute = "android:textStyle",
        method = "setTypeface"
    ),
)
object DataBindingAdapter {
    @BindingAdapter("header")
    @JvmStatic
    fun loadHeader(iv: ImageView, icon: String?) {
        Glide.with(iv.context).load(icon?.imgFullUrl).dontAnimate()
            .placeholder(R.drawable.shape_corners_2)
            .into(iv)
    }

    @BindingAdapter("imgNo")
    @JvmStatic
    fun loadIconNo(iv: ImageView, icon: String?) {
        iv.setBackgroundColor(-1)
        Glide.with(iv.context).load(icon?.imgFullUrl).dontAnimate().placeholder(iv.drawable)
            .into(iv)
    }

    @BindingAdapter("showPassword")
    @JvmStatic
    fun showPassword(et: EditText, show: Boolean) {
        et.transformationMethod = if (show) {
            HideReturnsTransformationMethod.getInstance()
        } else {
            PasswordTransformationMethod.getInstance()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @BindingAdapter("html")
    @JvmStatic
    fun wbHtml(wv: WebView, html: String?) {
        wv.isHorizontalScrollBarEnabled = false
        wv.isVerticalScrollBarEnabled = false
        wv.settings.defaultFontSize = 15
        wv.settings.defaultTextEncodingName = "UTF-8"
        wv.settings.javaScriptEnabled = true
        wv.setBackgroundColor(0)
        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean { //
                view.loadUrl(url)
                return true
            }
        }
        val h = "<html><head><style type=\"text/css\">body img{max-width:100%}</style></head>" +
                "<body style=\"text-align:justify;margin:0;font-size:15px;\">"
        //img{max-width:100%}需要一个div，
        // 部分手机使用对话框需要设置div的高度最小两行， style="min-height:48px;"
        wv.loadData(
            "$h <div><font color=\"%237C8594\">${removeDiv(html)}</font></div></body></html>",
            "text/html; charset=UTF-8",
            null
        )
    }

    private fun removeDiv(html: String?): String {
        return if (html.isNullOrEmpty()) {
            "暂无"
        } else {
            html.replace(Regex("<div[^>]*>"), "").replace("</div>", "")
        }
    }

    /**二维码*/
    @BindingAdapter(value = ["qr", "qrSize"], requireAll = false)
    @JvmStatic
    fun loadQR(iv: ImageView, url: String?, size: Int = -1) {
        if (url.isNullOrEmpty()) {
            iv.setImageBitmap(null)
        } else {
            thread {
                val i = if (size > 0) size else iv.width
                val s = if (i > 0) i else 250
                val qr = QRCodeUtil.createQRCodeBitmap(url, s, 0, color_white = 0)
                ui { iv.setImageBitmap(qr) }
            }
        }
    }

    @BindingConversion
    @JvmStatic
    fun convertColorToColorStateList(color: Int): ColorStateList? {
        return if (color == 0) null else ColorStateList.valueOf(color)
    }
}
