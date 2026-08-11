package com.lcg.base

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.TypedArray
import android.os.Build
import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.base.databinding.ActivityAppUpdaterBinding
import com.lcg.base.model.AppUpdater
import com.lcg.mylibrary.PermissionsActivity
import com.lcg.mylibrary.utils.PreferenceKTX
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.setContentViewBinding

class AppUpdaterActivity : PermissionsActivity() {
    private lateinit var binding: ActivityAppUpdaterBinding

    @AutoField
    var updater: com.lcg.base.bean.AppUpdater? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.O && isTranslucentOrFloating()) {
            fixOrientation()
        }
        super.onCreate(savedInstanceState)
        if (updater == null) {
            finish()
            return
        }
        binding = setContentViewBinding(R.layout.activity_app_updater)
        binding.infor = AppUpdater(this)
    }

    override fun onBackPressed() {
        binding.infor?.cancel(null)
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

    companion object {
        fun start(updater: com.lcg.base.bean.AppUpdater, force: Boolean = false) {
            if (!force && updater.importance == com.lcg.base.bean.AppUpdater.importance_infor) {
                val code = PreferenceKTX.getInt("VERSION_CODE", 0)
                if (code == updater.versionCode)
                    return
            }
            val context = UIUtils.getContext()
            val intent = IntentAppUpdaterActivityBuilder(context).setUpdater(updater).build()
            val activity = activities.lastOrNull()
            if (activity == null) {
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                }
            } else {
                activity.startActivity(intent)
            }
        }
    }
}
