package com.lcg.ycjy.activity.detail

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.annotation.Route
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.articleInfo
import com.lcg.ycjy.bean.Article
import com.lcg.ycjy.databinding.ActivityArticleDetailBinding
import com.lcg.ycjy.meetingInfo
import com.lcg.ycjy.model.detail.ArticleDetail

class ArticleActivity : BaseActivity() {
    @AutoField
    var article: Article? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (article == null) {
            finish()
            return
        }
        setContentViewBinding<ActivityArticleDetailBinding>(R.layout.activity_article_detail)
            .model = ArticleDetail(this, article!!)
    }

    companion object {
        fun start(activity: BaseActivity, article: Article) {
            if (article.articleType == 5 || article.cid == "5") {
                startMeeting(activity, article.id ?: "")
            } else {
                startArticle(activity, article.id ?: "")
            }
        }

        @Route("/meeting")
        fun startMeeting(activity: BaseActivity, id: String) {
            activity.meetingInfo(id) {
                it.cid = "5"
                val intent = IntentArticleActivityBuilder(activity).setArticle(it).build()
                activity.startActivity(intent)
            }
        }

        @Route("/information")
        fun startArticle(activity: BaseActivity, id: String) {
            activity.articleInfo(id) {
                val intent = IntentArticleActivityBuilder(activity).setArticle(it).build()
                activity.startActivity(intent)
            }
        }
    }
}
