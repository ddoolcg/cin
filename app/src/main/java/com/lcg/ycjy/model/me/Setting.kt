package com.lcg.ycjy.model.me

import android.view.View
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.fragment.newAlert
import com.lcg.ycjy.activity.me.AccountBindActivity
import com.lcg.ycjy.activity.me.AccountCancellationActivity
import com.lcg.ycjy.activity.me.ChangePasswordActivity

class Setting(activity: BaseActivity) : BaseObservableMe(activity) {
    init {
        titleText = "设置"
    }

    fun clickChangePassword(v: View?) {
        ChangePasswordActivity.start(activity!!)
    }

    fun clickBind(v: View?) {
        AccountBindActivity.start(activity!!)
    }

    fun clickDestroy(v: View?) {
        AccountCancellationActivity.start(activity!!)
    }

    fun logout(v: View?) {
        newAlert {
            message = "您是否要退出登录？"
            setNegative()
            setPositive {
                it.dismiss()
                com.lcg.ycjy.logout()
            }
        }.show(activity!!)
    }
}