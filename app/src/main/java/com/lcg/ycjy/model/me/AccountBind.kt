package com.lcg.ycjy.model.me

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import cn.jiguang.share.android.api.AuthListener
import cn.jiguang.share.android.api.JShareInterface
import cn.jiguang.share.android.api.Platform
import cn.jiguang.share.android.model.AccessTokenInfo
import cn.jiguang.share.android.model.BaseResponseInfo
import cn.jiguang.share.qqmodel.QQ
import cn.jiguang.share.wechat.Wechat
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.bean.UserInfo
import com.lcg.ycjy.thirdBind
import com.lcg.ycjy.thirdUnbind

class AccountBind(activity: BaseActivity, user: UserInfo) : BaseObservableMe(activity),
    AuthListener {
    @get:Bindable
    var wx = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.wx)
        }

    @get:Bindable
    var qq = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.qq)
        }

    init {
        titleText = "账号关联"
        user.tokenResponses?.forEach {
            when (it.type) {
                "1" -> {
                    wx = !it.token.isNullOrEmpty()
                }
                "2" -> {
                    qq = !it.token.isNullOrEmpty()
                }
            }
        }
    }

    fun bindWX(v: View?) {
        if (wx) {
            JShareInterface.removeAuthorize(Wechat.Name, this)
        } else {
            JShareInterface.authorize(Wechat.Name, this)
        }
    }

    fun bindQQ(v: View?) {
        if (qq) {
            JShareInterface.removeAuthorize(QQ.Name, this)
        } else {
            JShareInterface.authorize(QQ.Name, this)
        }
    }

    override fun onComplete(platform: Platform, action: Int, data: BaseResponseInfo?) {
        when (action) {
            Platform.ACTION_AUTHORIZING -> if (data is AccessTokenInfo) { //授权信息
                /*val token = data.token //token
                val expiration = data.expiresIn //token有效时间，时间戳
                val refresh_token = data.refeshToken //refresh_token*/
                val openid = data.openid //openid
                val b = platform.name == Wechat.Name
                thirdBind(openid, if (b) 1 else 2) {
                    if (b) {
                        wx = true
                    } else {
                        qq = true
                    }
                }
            }
            Platform.ACTION_REMOVE_AUTHORIZING -> {
                val b = platform.name == Wechat.Name
                thirdUnbind(if (b) 1 else 2) {
                    if (b) {
                        wx = false
                    } else {
                        qq = false
                    }
                }
            }
        }
    }

    override fun onError(p0: Platform?, action: Int, p2: Int, p3: Throwable?) {
        UIUtils.showToastSafe("操作失败")
    }

    override fun onCancel(platform: Platform, action: Int) {
        UIUtils.showToastSafe("取消操作")
    }
}