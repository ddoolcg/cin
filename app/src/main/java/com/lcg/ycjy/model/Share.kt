package com.lcg.ycjy.model

import android.view.View
import cn.jiguang.share.android.api.JShareInterface
import cn.jiguang.share.android.api.PlatActionListener
import cn.jiguang.share.android.api.Platform
import cn.jiguang.share.android.api.ShareParams
import cn.jiguang.share.qqmodel.QQ
import cn.jiguang.share.wechat.Wechat
import cn.jiguang.share.wechat.WechatMoments
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.activity.ShareActivity
import com.lcg.ycjy.bean.ShareBean


class Share(activity: BaseActivity, val bean: ShareBean) : BaseObservableMe(activity),
    PlatActionListener {
    private val imgs = bean.imgs?.split(",")
    val img1 = imgs?.getOrNull(0) ?: ""
    val img2 = imgs?.getOrNull(1) ?: ""
    val img3 = imgs?.getOrNull(2) ?: ""
    private val shareParams by lazy {
        val shareParams = ShareParams()
        shareParams.shareType = Platform.SHARE_IMAGE
        shareParams
    }

    /**
     * 微信
     */
    fun wechatClick(view: View) {
        if (JShareInterface.isClientValid(Wechat.Name)) {
            shareParams.imagePath = (activity as ShareActivity).getShareImage() //必须
            JShareInterface.share(Wechat.Name, shareParams, this)
        } else {
            UIUtils.showToastSafe("您还没有安装微信，请您安装后分享")
        }
    }


    /**
     * 朋友圈
     */
    fun wechatMementClick(view: View) {
        if (JShareInterface.isClientValid(WechatMoments.Name)) {
            shareParams.imagePath = (activity as ShareActivity).getShareImage() //必须
            JShareInterface.share(WechatMoments.Name, shareParams, this)
        } else {
            UIUtils.showToastSafe("您还没有安装微信，请您安装后分享")
        }
    }


    /**
     * QQ
     */
    fun qqClick(view: View) {
        if (JShareInterface.isClientValid(QQ.Name)) {
            shareParams.imagePath = (activity as ShareActivity).getShareImage() //必须
            JShareInterface.share(QQ.Name, shareParams, this)
        } else {
            UIUtils.showToastSafe("您还没有安装QQ，请您安装后分享")
        }
    }

    /**
     * 取消
     */
    fun canCel(view: View) {
        activity!!.finish()
    }

    /**
     * 不做任何事情
     */
    fun nothing(view: View) {
    }

    override fun onComplete(p0: Platform?, p1: Int, p2: HashMap<String, Any>?) {
        UIUtils.showToastSafe("分享成功")
        clickLeft(null)
    }

    override fun onError(p0: Platform?, p1: Int, p2: Int, p3: Throwable?) {
        UIUtils.showToastSafe("分享失败")
    }

    override fun onCancel(p0: Platform?, p1: Int) {
        UIUtils.showToastSafe("取消分享")
    }

}