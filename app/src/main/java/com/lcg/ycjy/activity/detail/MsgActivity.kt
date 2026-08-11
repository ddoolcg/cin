package com.lcg.ycjy.activity.detail

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Article
import com.lcg.ycjy.bean.Msg
import com.lcg.ycjy.databinding.ActivityMsgDetailBinding
import com.lcg.ycjy.meetingInfo
import com.lcg.ycjy.model.detail.MsgDetail
import com.lcg.ycjy.msgRead

class MsgActivity : BaseActivity() {
    @AutoField
    var msg: Msg? = null

    @AutoField
    var meet: Article? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        if (msg == null) {
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityMsgDetailBinding>(R.layout.activity_msg_detail)
            .model = MsgDetail(this, msg!!, meet)
    }

    companion object {
        fun start(activity: BaseActivity, msg: Msg) {
            msgRead(msg.id)
            when (msg.msgType) { //消息类别（1：会议，2：项目，3：产品，4：课程，5：系统）
                1 -> {
                    val builder = IntentMsgActivityBuilder(activity).setMsg(msg)
                    activity.meetingInfo(msg.businessId ?: "") {
                        builder.setMeet(it)
                        activity.startActivity(builder.build())
                    }
                }
                2 -> {
                    ProjectActivity.start(activity, msg.businessId)
                }
                3 -> {
                    ProductActivity.start(activity, msg.businessId)
                }
                4 -> {
                    CourseActivity.start(activity, msg.businessId ?: "")
                }
            }
        }
    }
}
