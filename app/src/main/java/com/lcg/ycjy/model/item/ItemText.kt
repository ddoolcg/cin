package com.lcg.ycjy.model.item

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.R

/**
 * 文本
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ItemText(
    val content: String,
    override val layoutId: Int = R.layout.item_text,
    val click: ((ItemText) -> Unit)? = null
) : CommentAdapter.Item() {
    override val variableId: Int = BR.item
    var tag: Any? = null
    fun click(v: View?) {
        click?.invoke(this)
    }

    override fun toString(): String {
        return content
    }
}