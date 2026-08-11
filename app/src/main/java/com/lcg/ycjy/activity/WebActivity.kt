package com.lcg.ycjy.activity

import android.app.Activity
import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityFragmentBinding
import com.lcg.ycjy.fragment.WebViewFragment

/**
 * WebActivity
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2019/12/26 17:24
 */
class WebActivity : BaseActivity() {
    private lateinit var binding: ActivityFragmentBinding
    private var wvf: WebViewFragment? = null

    @AutoField
    var url: String? = null

    @AutoField
    var title: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = setContentViewBinding(R.layout.activity_fragment)
        binding.title = BaseObservableMe(this).apply {
            titleText = title ?: getString(R.string.app_name)
        }
        binding.fl.setBackgroundColor(-1)
        wvf = WebViewFragment.newInstance(url ?: "")
        wvf!!.setTitleObserver {
            if (it.isNotEmpty())
                binding.title?.titleText = it
        }
        supportFragmentManager.beginTransaction().add(R.id.fl, wvf!!).commit()
    }

    override fun onBackPressed() {
        if (wvf?.onBackPressed() != true) {
            super.onBackPressed()
        }
    }

    companion object {
        fun start(activity: Activity, url: String, title: String? = null) {
            val intent = IntentWebActivityBuilder(activity).setTitle(title).setUrl(url).build()
            activity.startActivity(intent)
        }
    }
}