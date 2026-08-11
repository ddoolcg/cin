package com.lcg.ycjy.activity.me

import android.os.Bundle
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivitySettingBinding
import com.lcg.ycjy.model.me.Setting

/**
 * 设置页面
 */
class SettingActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivitySettingBinding>(R.layout.activity_setting)
            .model = Setting(this)
    }

    companion object {
        fun start(activity: BaseActivity) {
            activity.startActivity(SettingActivity::class.java)
        }
    }
}