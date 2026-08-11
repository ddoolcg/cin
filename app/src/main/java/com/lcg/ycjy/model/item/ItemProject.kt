package com.lcg.ycjy.model.item

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Project

/**
 * 项目
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ItemProject(
    val bean: Project,
    override val layoutId: Int = R.layout.item_project,
    private val click: (ItemProject) -> Unit
) : CommentAdapter.Item() {
    override val variableId: Int = BR.item
    val tags = arrayListOf<ItemTag>()

    init {
        bean.cateName?.split(".")?.forEach {
            if (it.isNotEmpty()) {
                tags.add(ItemTag(it))
            }
        }
    }

    fun click(v: View?) {
        click.invoke(this)
    }
}
