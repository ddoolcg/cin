package com.lcg.ycjy.activity

import android.os.Bundle
import android.view.View
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.PreferenceKTX
import com.lcg.ycjy.R
import com.lcg.ycjy.fragment.WebViewFragment
import com.lcg.ycjy.preInit

class PermissionsTipActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permissions_tip)
        findViewById<View>(R.id.over).setOnClickListener { }
        findViewById<View>(R.id.finish).setOnClickListener {
            PreferenceKTX.setBoolean("init", false)
            preInit()
            finish()
        }
        findViewById<View>(R.id.exit).setOnClickListener { activities.forEach { it.finish() } }
        supportFragmentManager.beginTransaction()
            .add(R.id.fl, WebViewFragment.newInstance("http://www.yucaizhihui.cn/xy/2.htm"))
            .commit()
    }

    override fun onBackPressed() {}

    companion object {
        fun start(activity: BaseActivity) {
            activity.startActivity(PermissionsTipActivity::class.java)
        }
    }
}