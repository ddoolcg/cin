package com.lcg.ycjy.model.me

import android.os.CountDownTimer
import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.resetPwd
import com.lcg.ycjy.sendCode


class ChangePassword(activity: BaseActivity, private val phone: String) :
    BaseObservableMe(activity) {
    val tip: String

    @get:Bindable
    var password = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.password)
        }

    @get:Bindable
    var showPassword = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.showPassword)
        }

    @get:Bindable
    var rePassword = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.rePassword)
        }

    @get:Bindable
    var showRePassword = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.showRePassword)
        }

    @get:Bindable
    var code = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.code)
        }

    @get:Bindable
    var time = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.time)
        }
    private val timer = object : CountDownTimer(60000, 200) {
        override fun onTick(p0: Long) {
            time = "${p0 / 1000}s"
        }

        override fun onFinish() {
            time = ""
        }
    }

    init {
        titleText = "修改密码"
        tip = "验证发送到${phone.substring(0..2)}***${phone.substring(7)}，请注意查收"
        sendCode(null)
    }

    override fun clickLeft(v: View?) {
        activity!!.onBackPressed()
    }


    fun sendCode(v: View?) {
        when {
            time.isNotEmpty() -> {}
            else -> sendCode(phone) { code = it; timer.start() }
        }
    }


    fun next(v: View?) {
        if (checkCode() && checkPassword()) {
            resetPwd(phone, password, code) {
                UIUtils.showToastSafe("修改成功")
                clickLeft(null)
            }
        }
    }

    /**检查密码*/
    private fun checkPassword(): Boolean {
        return when {
            password.isEmpty() -> {
                UIUtils.showToastSafe("请输入密码")
                false
            }
            !"^(?=.*\\d)(?=.*[a-zA-Z])[a-zA-Z0-9]{8,20}$".toRegex().matches(password) -> {
                UIUtils.showToastSafe("8-20个字符，⾄少1个字母和1个数字")
                false
            }
            password != rePassword -> {
                UIUtils.showToastSafe("两次密码不一致")
                false
            }
            else -> true
        }
    }

    /**检查验证码*/
    private fun checkCode(): Boolean {
        return when {
            code.isEmpty() -> {
                UIUtils.showToastSafe("请输入验证码")
                false
            }
            code.length == 8 || code.length == 6 -> {
                true
            }
            else -> {
                UIUtils.showToastSafe("验证码无效")
                false
            }
        }
    }
}