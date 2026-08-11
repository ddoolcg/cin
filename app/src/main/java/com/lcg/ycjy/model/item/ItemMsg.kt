package com.lcg.ycjy.model.item

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.detail.MsgActivity
import com.lcg.ycjy.bean.Msg
import com.lcg.ycjy.msgTypeIcon


class ItemMsg(activity: BaseActivity, private val msg: Msg) : CommentAdapter.Item(activity) {
    override val layoutId: Int = R.layout.item_msg
    override val variableId: Int = BR.item
    val icon = msg.msgType.msgTypeIcon
    val sys = msg.msgType == 5
    val red = msg.isRead != 1
    val meetingFlag = msg.msgType == 1 && msg.attendStatus == 4
    val type = when (msg.msgType) {
        1 -> "会议通知"
        2 -> "项目通知"
        3 -> "产品通知"
        4 -> "课程通知"
        5 -> "系统消息"
        else -> "其它消息"
    }
    val time = msg.updateTime ?: msg.createTime
    val message = msg.messageContent?.msg

    //
    val img = msg.messageContent?.image
    val title = msg.messageContent?.title
    val content = msg.messageContent?.describe
    fun click(v: View?) {
        MsgActivity.start(activity!!, msg)
    }
}