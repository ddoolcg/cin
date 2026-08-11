package com.lcg.ycjy.model

import android.os.CountDownTimer
import android.text.Spannable
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.view.View
import androidx.core.text.buildSpannedString
import androidx.databinding.Bindable
import cn.jiguang.share.android.api.AuthListener
import cn.jiguang.share.android.api.JShareInterface
import cn.jiguang.share.android.api.Platform
import cn.jiguang.share.android.model.AccessTokenInfo
import cn.jiguang.share.android.model.BaseResponseInfo
import cn.jiguang.share.android.model.UserInfo
import cn.jiguang.share.qqmodel.QQ
import cn.jiguang.share.wechat.Wechat
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.isPhone
import com.lcg.ycjy.*
import com.lcg.ycjy.activity.WebActivity


/**
 * 认证：登陆、修改密码、重置密码
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class Author(activity: BaseActivity) : BaseObservableMe(activity), AuthListener {
    /**类型：0=验证码登陆 1=账号密码 2=第三方登陆绑定手机 3=重置密码 4=修改密码*/
    @get:Bindable
    var type = -1
        set(value) {
            field = value
            notifyPropertyChanged(BR.type)
            showBack = value != 0
            titleText = if (value == 2) "绑定账号" else ""
            notifyPropertyChanged(BR.headText)
            notifyPropertyChanged(BR.btnText)
        }

    @get:Bindable
    val headText: String
        get() = when (type) {
            0 -> "手机号登录/注册"
            1 -> "账号密码登录"
            3 -> "忘记密码"
            4 -> "重新设置新密码"
            else -> ""
        }

    @get:Bindable
    val btnText: String
        get() = if (type in 0..2) {
            "登 录"
        } else {
            "下一步"
        }

    @get:Bindable
    var phone = BuildConfig.USERNAME
        set(value) {
            field = value
            notifyPropertyChanged(BR.phone)
        }

    @get:Bindable
    var password = BuildConfig.PASSWORD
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

    @get:Bindable
    var avatar: String? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.avatar)
        }

    @get:Bindable
    var nikeName = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.nikeName)
        }

    @get:Bindable
    var agreement = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.agreement)
        }
    val bottomText = buildSpannedString {
        this.append("同意")
        this.append("《用户协议》", object : ClickableSpan() {
            override fun updateDrawState(ds: TextPaint) {
            }

            override fun onClick(widget: View) {
                WebActivity.start(activity, "http://www.yucaizhihui.cn/xy/1.htm", "用户使用协议")
            }
        }, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        this.append("和")
        this.append("《隐私政策》", object : ClickableSpan() {
            override fun updateDrawState(ds: TextPaint) {
            }

            override fun onClick(widget: View) {
                WebActivity.start(activity, "http://www.yucaizhihui.cn/xy/4.htm", "隐私政策")
            }
        }, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
    }

    init {
        type = 0
    }

    override fun clickLeft(v: View?) {
        activity!!.onBackPressed()
    }

    fun clearPhone(v: View?) {
        phone = ""
    }

    fun sendCode(v: View?) {
        if (!checkPhone()) return
        when {
            time.isNotEmpty() -> {}
            else -> sendCode(phone) { code = it; timer.start() }
        }
    }

    fun loginQQ(v: View?) {
        if (!agreement) {
            UIUtils.showToastSafe("您还没同意《用户协议》和《隐私政策》")
            return
        }
        if (JShareInterface.isClientValid(QQ.Name)) {
            JShareInterface.authorize(QQ.Name, this)
        } else {
            UIUtils.showToastSafe("您还没有安装QQ")
        }
    }

    fun loginWX(v: View?) {
        if (!agreement) {
            UIUtils.showToastSafe("您还没同意《用户协议》和《隐私政策》")
            return
        }
        if (JShareInterface.isClientValid(Wechat.Name)) {
            JShareInterface.authorize(Wechat.Name, this)
        } else {
            UIUtils.showToastSafe("您还没有安装微信")
        }
    }

    fun next(v: View?) {
        if (!agreement) {
            UIUtils.showToastSafe("您还没同意《用户协议》和《隐私政策》")
            return
        }
        //
        if (!checkPhone()) return
        when (type) {
            0 -> {
                if (checkCode())
                    loginMobile(phone, code) {
                        code = ""
                        time = ""
                        activity!!.getUserInfo()
                    }
            }
            1 -> {
                if (checkPassword())
                    login(phone, password) { activity!!.getUserInfo() }
            }
            2 -> {
                if (checkCode())
                    loginMobile(phone, code) {
                        if (openid != null && loginType != null)
                            thirdBind(openid!!, loginType!!) {
                                activity!!.getUserInfo()
                            }
                    }
            }
            3 -> {
                if (checkCode())
                    type = 4
            }
            4 -> if (checkPassword()) resetPwd(phone, password, code) { type = 1 }
        }
    }

    /**检查电话*/
    private fun checkPhone(): Boolean {
        return when {
            phone.isEmpty() -> {
                UIUtils.showToastSafe("请输入手机号码")
                false
            }
            !phone.isPhone() -> {
                UIUtils.showToastSafe("手机号码无效")
                false
            }
            else -> true
        }
    }

    /**检查密码*/
    private fun checkPassword(): Boolean {
        return when {
            password.isEmpty() -> {
                UIUtils.showToastSafe("请输入密码")
                false
            }
            type == 1 -> {
                true
            }
            !"^(?=.*\\d)(?=.*[a-zA-Z])[a-zA-Z0-9]{8,20}$".toRegex().matches(password) -> {
                UIUtils.showToastSafe("8-20个字符，⾄少1个字母和1个数字")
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

    private var openid: String? = null
    private var loginType: Int? = null
    override fun onComplete(platform: Platform, action: Int, data: BaseResponseInfo) {
        when (action) {
            Platform.ACTION_AUTHORIZING -> if (data is AccessTokenInfo) { //授权信息
                /*val token = data.token //token
                val expiration = data.expiresIn //token有效时间，时间戳
                val refresh_token = data.refeshToken //refresh_token*/
                openid = data.openid //openid
                loginType = if (platform.name == Wechat.Name) 1 else 2
                loginThird(openid!!, loginType!!) {
                    if (it?.phone.isNullOrEmpty()) {
                        type = 2
                    } else {
                        activity!!.getUserInfo()
                    }
                }
                JShareInterface.getUserInfo(platform.name, this)
            }
            Platform.ACTION_USER_INFO -> if (data is UserInfo) {      //第三方个人信息
                nikeName = data.name  //昵称
                avatar = data.imageUrl  //头像url
            }
        }
    }

    override fun onError(p0: Platform?, action: Int, p2: Int, p3: Throwable?) {
        when (action) {
            Platform.ACTION_AUTHORIZING -> UIUtils.showToastSafe("授权失败")
        }
    }

    override fun onCancel(platform: Platform, action: Int) {
        when (action) {
            Platform.ACTION_AUTHORIZING -> UIUtils.showToastSafe("取消授权")
        }
    }
}