package com.lcg.ycjy.activity.me

import android.os.Bundle
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.isPhone
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityAccountCancellationBinding
import com.lcg.ycjy.model.me.AccountCancellation
import com.lcg.ycjy.user

/**
 * 账号注销页面
 */
class AccountCancellationActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val phone = user?.phone
        if (phone?.isPhone() != true) {
            UIUtils.showToastSafe("您的预留的手机号码有误")
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityAccountCancellationBinding>(R.layout.activity_account_cancellation)
            .model = AccountCancellation(this, phone)
    }

    companion object {
        fun start(activity: BaseActivity) {
            activity.startActivity(AccountCancellationActivity::class.java)
        }
    }
}