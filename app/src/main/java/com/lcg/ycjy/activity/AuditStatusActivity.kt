package com.lcg.ycjy.activity

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.saveToken
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityAuditStatusBinding
import com.lcg.ycjy.model.AuditStatus

class AuditStatusActivity : BaseActivity() {
    @AutoField
    var refuse: Boolean? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityAuditStatusBinding>(R.layout.activity_audit_status)
            .model = AuditStatus(this, refuse ?: false)
    }

    override fun onBackPressed() {
        if (activities.lastOrNull { it is UserPerfectActivity } == null)
            saveToken(null)
        super.onBackPressed()
    }

    companion object {
        fun start(activity: BaseActivity, refuse: Boolean) {
            val intent = IntentAuditStatusActivityBuilder(activity).setRefuse(refuse).build()
            activity.startActivity(intent)
        }
    }
}