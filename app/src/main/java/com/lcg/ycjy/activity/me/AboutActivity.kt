package com.lcg.ycjy.activity.me

import android.os.Bundle
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityAboutBinding
import com.lcg.ycjy.model.me.About

/**
 * 关于页面
 */
class AboutActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityAboutBinding>(R.layout.activity_about)
            .model = About(this);
    }

    companion object {
        fun start(activity: BaseActivity) {
            activity.startActivity(AboutActivity::class.java)
        }
    }
}