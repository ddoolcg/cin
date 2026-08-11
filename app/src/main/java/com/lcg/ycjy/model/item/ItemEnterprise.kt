package com.lcg.ycjy.model.item

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.utils.emptyTo
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Enterprise

/**
 * 企业
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ItemEnterprise(
    val bean: Enterprise,
    private val click: (ItemEnterprise) -> Unit
) : CommentAdapter.Item() {
    override val layoutId: Int = R.layout.item_enterprise
    override val variableId: Int = BR.item
    val serviceScope = "主营：${bean.mainBusiness emptyTo "未知"}"
    val constructionLevel = "企业评级：${bean.enterpriseGrade emptyTo "无"}"
    fun click(v: View?) {
        click.invoke(this)
    }
}
