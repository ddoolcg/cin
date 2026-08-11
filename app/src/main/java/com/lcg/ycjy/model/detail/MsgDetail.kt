package com.lcg.ycjy.model.detail

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.bean.Article
import com.lcg.ycjy.bean.Msg
import com.lcg.ycjy.meetingsMsgReceipt

class MsgDetail(activity: BaseActivity, val msg: Msg, val meet: Article?) :
    BaseObservableMe(activity) {
    val img = meet?.imageInput ?: msg.messageContent?.image
    val title = meet?.title ?: msg.messageContent?.title
    val content = meet?.content ?: msg.messageContent?.describe

    @get:Bindable
    var attend = meet?.attendStatus != 4
        set(value) {
            field = value
            notifyPropertyChanged(BR.attend)
            if (value)
                meet!!.attendStatus = 4
        }
    var num = meet?.attendNum?.toString() ?: ""
    var comment = meet?.remark ?: ""

    init {
        titleText = if (meet == null) "消息详情" else "参会回执"
    }

    /**回持*/
    override fun clickRight(v: View?) {
        when {
            num.isEmpty() -> UIUtils.showToastSafe("请输入参会人数")
            comment.isEmpty() -> UIUtils.showToastSafe("请输入备注信息")
            num.toIntOrNull() == null -> UIUtils.showToastSafe("参会人数必须是一个合法的数字")
            else -> meetingsMsgReceipt(msg.businessId, msg.id, num, comment) { attend = false }
        }
    }
}