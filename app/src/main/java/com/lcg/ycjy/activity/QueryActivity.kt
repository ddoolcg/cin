package com.lcg.ycjy.activity

import android.os.Bundle
import android.view.MotionEvent
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityQueryBinding
import com.lcg.ycjy.model.Query

class QueryActivity : BaseActivity() {
    @AutoField
    var type: Int? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding =
            setContentViewBinding<ActivityQueryBinding>(R.layout.activity_query)
        val query = Query(this, type ?: 0)
        if (type == TYPE_SELECT_PROJECT || type == TYPE_SELECT_ENTERPRISE) {
            query.titleText = if (type == TYPE_SELECT_PROJECT) "项目" else "企业"
            binding.vs.viewStub?.let {
                it.layoutResource = R.layout.comment_title
                it.inflate()
            }
        }
        binding.model = query
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        UIUtils.hideInputMethodManager(this)
        return super.dispatchTouchEvent(ev)
    }

    companion object {
        /**资讯搜索*/
        const val TYPE_ARTICLE = 0

        /**分类搜索*/
        const val TYPE_CATEGORY = 1

        /**课程搜索*/
        const val TYPE_COURSE = 2

        /**选项目*/
        const val TYPE_SELECT_PROJECT = 3

        /**选企业*/
        const val TYPE_SELECT_ENTERPRISE = 4
        fun start(activity: BaseActivity, type: Int) {
            val intent = IntentQueryActivityBuilder(activity).setType(type).build()
            when (type) {
                TYPE_SELECT_PROJECT -> activity.startActivityForResult(
                    intent,
                    UserPerfectActivity.CODE_PROJECT
                )
                TYPE_SELECT_ENTERPRISE -> activity.startActivityForResult(
                    intent,
                    UserPerfectActivity.CODE_ENTERPRISE
                )
                else -> activity.startActivity(intent)
            }
        }
    }
}