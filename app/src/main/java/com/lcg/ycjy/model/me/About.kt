package com.lcg.ycjy.model.me


import android.view.View
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.ycjy.BuildConfig
import com.lcg.ycjy.activity.WebActivity


class About(activity: BaseActivity) : BaseObservableMe(activity) {
    val ver = "推广中心V${BuildConfig.VERSION_NAME}"

    init {
        titleText = "关于"
    }

    fun agreement(v: View?) {
        WebActivity.start(activity!!, "http://www.yucaizhihui.cn/xy/1.htm", "用户使用协议")
    }

    fun privacy(v: View?) {
        WebActivity.start(activity!!, "http://www.yucaizhihui.cn/xy/4.htm", "隐私政策")
    }
}