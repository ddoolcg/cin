package com.lcg.ycjy.activity.detail

import android.os.Bundle
import android.view.View
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityUserInfoDetailBinding
import com.lcg.ycjy.focusUserInfo
import com.lcg.ycjy.model.detail.UserInfo
import com.lcg.ycjy.user

class UserInfoActivity : BaseActivity() {
    @AutoField
    var info: com.lcg.ycjy.bean.UserInfo? = null

    @AutoField
    var isMe: Boolean? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        if (info == null) {
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        val binding =
            setContentViewBinding<ActivityUserInfoDetailBinding>(R.layout.activity_user_info_detail)
        val userInfo = UserInfo(this, info!!)
        binding.vs.viewStub?.let {
            it.layoutResource =
                if (userInfo.userRole == "10") R.layout.layout_user_info_detail_enterprise else R.layout.layout_user_info_detail
            it.inflate()
        }
        binding.model = userInfo
        val max = UIUtils.dip2px(204f)
        val h = UIUtils.dip2px(44f)
        binding.sv.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            binding.model?.titleText = if (scrollY > max) "用户信息" else ""
            var i = scrollY + h - max
            if (i < 0) i = 0 else if (i > h) i = h
            findViewById<View>(R.id.title).setBackgroundColor(0x3C424C or ((0XFF * i / h) shl 24))
        }
    }

    companion object {
        fun start(activity: BaseActivity, id: String?) {
            activity.focusUserInfo(id) {
                val intent = IntentUserInfoActivityBuilder(activity).setInfo(it).build()
                activity.startActivity(intent)
            }
        }

        fun start(activity: BaseActivity) {
            activity.focusUserInfo(user?.uid) {
                val intent =
                    IntentUserInfoActivityBuilder(activity).setInfo(it).setIsMe(true).build()
                activity.startActivity(intent)
            }
        }
    }
}