package com.lcg.ycjy.activity

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.saveToken
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityIdCardBinding
import com.lcg.ycjy.model.IdCard

class IdCardActivity : BaseActivity() {
    @AutoField
    var roleId: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        if (roleId.isNullOrEmpty()) {
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityIdCardBinding>(R.layout.activity_id_card)
            .model = IdCard(this, roleId!!)
    }

    override fun onBackPressed() {
        if (activities.lastOrNull { it is RoleListActivity } == null)
            saveToken(null)
        super.onBackPressed()
    }

    companion object {
        fun start(activity: BaseActivity, roleId: String) {
            val intent = IntentIdCardActivityBuilder(activity).setRoleId(roleId).build()
            activity.startActivity(intent)
        }
    }
}