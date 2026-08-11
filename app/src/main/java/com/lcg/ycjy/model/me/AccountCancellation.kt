package com.lcg.ycjy.model.me

import android.view.View
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.fragment.newAlert
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.activity.AuthorActivity
import com.lcg.ycjy.userCancellation

class AccountCancellation(activity: BaseActivity, phone: String) : BaseObservableMe(activity) {
    val tip: String

    init {
        titleText = "账号注销"
        tip = "将${phone.substring(0..2)}***${phone.substring(7)}所绑定的账户注销"
    }

    override fun clickRight(v: View?) {
        newAlert {
            message = "您是否要$tip？"
            setNegative()
            setPositive {
                it.dismiss()
                userCancellation {
                    AuthorActivity.start()
                    UIUtils.showToastSafe("注销成功")
                }
            }
        }.show(activity!!)
    }
}