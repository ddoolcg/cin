package com.lcg.ycjy.model.item

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.detail.ArticleActivity
import com.lcg.ycjy.bean.Article


class ItemArticle(activity: BaseActivity, val article: Article) : CommentAdapter.Item(activity) {
    override val layoutId: Int = R.layout.item_article
    override val variableId: Int = BR.item

    /**true=文章或会议 false=信息或公告*/
    val flag = article.cid == "1" || article.cid == "5"
    val user = ItemUser(
        activity,
        article.uid,
        article.publishIcon,
        article.publishRole,
        if ("20" == article.publishRole) article.author else article.enterpriseName,
        if ("20" == article.publishRole) "${article.enterpriseName}  ${article.createTime}" else "评级：${article.enterpriseGrade} ${article.enterpriseTypeValue} ${article.createTime}"
    ).also { it.focus = article.fucos == 1 }
    val img1: String
    val img2: String
    val img3: String
    val tip: String = "${article.author}  ${article.createTime}"

    init {
        val list = article.imageInput?.split(",")
        img1 = list?.getOrNull(0) ?: ""
        img2 = list?.getOrNull(1) ?: ""
        img3 = list?.getOrNull(2) ?: ""
    }

    fun click(v: View?) {
        ArticleActivity.start(activity!!, article)
    }
}