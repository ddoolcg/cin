package com.lcg.ycjy.activity.me

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.UserInfo
import com.lcg.ycjy.databinding.ActivityAccountBindBinding
import com.lcg.ycjy.getUserInfo
import com.lcg.ycjy.model.me.AccountBind

class AccountBindActivity : BaseActivity() {
    @AutoField
    var user: UserInfo? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        if (user == null) {
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityAccountBindBinding>(R.layout.activity_account_bind)
            .model = AccountBind(this, user!!)
    }

    companion object {
        fun start(activity: BaseActivity) {
            activity.getUserInfo {
                val intent = IntentAccountBindActivityBuilder(activity).setUser(it).build()
                activity.startActivity(intent)
            }
        }
    }
}
