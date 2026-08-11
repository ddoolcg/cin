package com.lcg.ycjy.model.item

import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.R

/**
 * tag
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ItemTag(val content: String, override val layoutId: Int = R.layout.item_tag) :
    CommentAdapter.Item() {
    override val variableId: Int = BR.item
}