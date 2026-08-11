package com.lcg.ycjy.activity

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.saveToken
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Role
import com.lcg.ycjy.databinding.ActivityRoleListBinding
import com.lcg.ycjy.model.RoleList
import com.lcg.ycjy.queryRoleList

class RoleListActivity : BaseActivity() {
    @AutoField
    var list: ArrayList<Role>? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!list.isNullOrEmpty())
            setContentViewBinding<ActivityRoleListBinding>(R.layout.activity_role_list)
                .model = RoleList(this)
    }

    override fun onBackPressed() {
        saveToken(null)
        super.onBackPressed()
    }

    companion object {
        fun start(activity: BaseActivity) {
            activity.queryRoleList {
                if (it.isEmpty()) {
                    UIUtils.showToastSafe("数据异常")
                } else {
                    val intent = IntentRoleListActivityBuilder(activity).setList(it).build()
                    activity.startActivity(intent)
                }
            }
        }
    }

}