package com.lcg.ycjy.activity.me

import android.os.Bundle
import android.view.MotionEvent
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.isPhone
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityChangePasswordBinding
import com.lcg.ycjy.model.me.ChangePassword
import com.lcg.ycjy.user

class ChangePasswordActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val phone = user?.phone
        if (phone?.isPhone() != true) {
            UIUtils.showToastSafe("您的预留的手机号码有误")
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityChangePasswordBinding>(R.layout.activity_change_password)
            .model = ChangePassword(this, phone)
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        UIUtils.hideInputMethodManager(this)
        return super.dispatchTouchEvent(ev)
    }

    companion object {
        fun start(activity: BaseActivity) {
            activity.startActivity(ChangePasswordActivity::class.java)
        }
    }
}