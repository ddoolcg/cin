package com.lcg.ycjy.model.detail

import android.content.res.ColorStateList
import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.ShareActivity
import com.lcg.ycjy.attendMeeting
import com.lcg.ycjy.bean.Article
import com.lcg.ycjy.bean.ShareBean
import com.lcg.ycjy.favorite
import com.lcg.ycjy.model.item.ItemUser

class ArticleDetail(activity: BaseActivity, val article: Article) : BaseObservableMe(activity) {
    @get:Bindable
    var favorite: Boolean = article.collection == 1 || article.collectFlag == true
        set(value) {
            field = value
            notifyPropertyChanged(BR.favorite)
        }
    val title = article.title ?: ""
    val content = article.content
    val user = ItemUser(
        activity,
        article.uid,
        article.publishIcon,
        article.publishRole,
        if ("20" == article.publishRole) article.author else article.enterpriseName,
        if ("20" == article.publishRole) "${article.enterpriseName}  ${article.createTime}" else "评级：${article.enterpriseGrade} ${article.enterpriseTypeValue} ${article.createTime}"
    ).also { it.focus = article.fucos == 1 }

    //会议
    val meeting = article.cid == "5"

    /**参会人员*/
    val joiner = arrayListOf<ItemUser>()

    @get:Bindable
    var btnStatus = -1
        set(value) {
            field = value
            notifyPropertyChanged(BR.btnStatus)
            notifyPropertyChanged(BR.btnText)
            notifyPropertyChanged(BR.btnColor)
        }

    @get:Bindable
    val btnText: String
        get() {
            return when (btnStatus) {
                0 -> "我要参会"
                1 -> "参会申请中"
                2 -> "确认参会"
                3 -> "已参会"
                else -> ""
            }
        }
    @get:Bindable
    val btnColor: ColorStateList?
        get() {
            return when (btnStatus) {
                0 -> null
                1 -> UIUtils.getColorStateList(R.color.color_yellow)
                2 -> UIUtils.getColorStateList(R.color.text_tag_checked)
                3 -> UIUtils.getColorStateList(R.color.text_gray)
                else -> null
            }
        }
    init {
        titleText = when (article.cid) { //1:文章，2:信息，3:公告,4:直播,5:会议
            "1" -> "文章详情"
            "2" -> "信息详情"
            "3" -> "公告详情"
            "4" -> "直播详情"
            "5" -> "会议详情"
            else -> "详情"
        }
        //
        if (meeting) {
            btnStatus = when {
                article.attendStatus == 4 -> 3 //已参会
                article.attendStatus == 3 -> 2 //待确认参会（未发回执）
                (article.attendStatus == 1 || article.attendStatus == 2)
                        && (article.status == 0 || article.status == 1) -> 1 //参会申请中
                article.status == 0 || article.status == 1 -> 0 //我要参会
                else -> -1 //会议已过期或已取消
            }
            //
            article.attendMeetingsUsers?.mapTo(joiner) {
                ItemUser(
                    activity,
                    it.uid,
                    it.avatar,
                    it.userRole,
                    it.nickname,
                    it.certification,
                    R.layout.item_user_header
                )
            }
        }
    }

    /**参会*/
    fun commit(v: View?) {
        attendMeeting(article.id) { btnStatus = 1 }
    }

    override fun clickRight(v: View?) {
        favorite = !favorite
        favorite(favorite, if (meeting) 5 else 3, article.id ?: "") {
            favorite = !favorite
        }
    }

    fun share(v: View?) {
        if (article.articleType == 5 || article.cid == "5") {
            ShareActivity.start(
                activity!!, ShareBean(
                    article.title,
                    article.descr,
                    article.imageInput,
                    "https://bi4nmg.jgmlink.cn/AalV?${if (article.articleType == 5 || article.cid == "5") "meeting" else "information"}=${article.id}",
                    "会议时间：${article.beginTime}-${article.endTime}",
                    "会议地点：${article.address}"
                )
            )
        } else {
            ShareActivity.start(
                activity!!, ShareBean(
                    article.title,
                    article.descr,
                    article.imageInput,
                    "https://bi4nmg.jgmlink.cn/AalV?${if (article.articleType == 5 || article.cid == "5") "meeting" else "information"}=${article.id}"
                )
            )
        }
    }
}