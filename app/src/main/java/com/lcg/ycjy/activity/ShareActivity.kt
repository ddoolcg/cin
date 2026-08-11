package com.lcg.ycjy.activity

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.TypedArray
import android.os.Build
import android.os.Bundle
import android.view.View
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.DataBindingAdapter
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.ShareBean
import com.lcg.ycjy.cut
import com.lcg.ycjy.databinding.ActivityShareBinding
import com.lcg.ycjy.model.Share

class ShareActivity : BaseActivity() {
    @AutoField
    var bean: ShareBean? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.O && isTranslucentOrFloating()) {
            fixOrientation()
        }
        super.onCreate(savedInstanceState)
        if (bean == null) {
            finish()
            return
        }
        //
        setContentViewBinding<ActivityShareBinding>(R.layout.activity_share).let {
            it.share = Share(this, bean!!)
            DataBindingAdapter.loadQR(findViewById(R.id.qr), bean!!.url, 160)
        }
    }

    /**判断是否是沉浸式*/
    private fun isTranslucentOrFloating(): Boolean {
        var isTranslucentOrFloating = false
        try {
            val styleableRes =
                Class.forName("com.android.internal.R\$styleable").getField("Window")
                    .get(null) as IntArray
            val ta = obtainStyledAttributes(styleableRes)
            val m = ActivityInfo::class.java.getMethod(
                "isTranslucentOrFloating",
                TypedArray::class.java
            )
            m.isAccessible = true
            isTranslucentOrFloating = m.invoke(null, ta) as Boolean
            m.isAccessible = false
        } catch (e: Exception) {
        }
        return isTranslucentOrFloating
    }

    /**设置screenOrientation为SCREEN_ORIENTATION_UNSPECIFIED*/
    private fun fixOrientation(): Boolean {
        try {
            val field = Activity::class.java.getDeclaredField("mActivityInfo")
            field.isAccessible = true
            val o = field.get(this) as ActivityInfo
            o.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            field.isAccessible = false
            return true
        } catch (e: Exception) {
        }
        return false
    }

    /**获取分享图片*/
    fun getShareImage(): String {
        return findViewById<View>(R.id.content)?.cut() ?: ""
    }

    companion object {
        @JvmStatic
        fun start(activity: Activity, bean: ShareBean) {
            val intent = IntentShareActivityBuilder(activity)
                .setBean(bean).build()
            activity.startActivity(intent)
        }
    }

}