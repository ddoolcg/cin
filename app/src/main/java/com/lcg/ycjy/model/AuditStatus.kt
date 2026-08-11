package com.lcg.ycjy.model

import android.view.View
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.ycjy.activity.UserPerfectActivity


/**
 * 实名认证
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class AuditStatus(activity: BaseActivity, val refuse: Boolean) : BaseObservableMe(activity) {
    val redTip = "信息审核失败"
    val tip = if (refuse) "资料有误请重新提交" else "信息审核中，请耐心等待，审核结果会推送通知和短信通知..."

    init {
        titleText = "信息审核"
    }

    override fun clickLeft(v: View?) {
        activity!!.onBackPressed()
    }

    override fun clickRight(v: View?) {
        UserPerfectActivity.start(activity!!)
    }
}