package com.lcg.ycjy.model.item

import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.EnterpriseOperator


class ItemEnterpriseOperator(val bean: EnterpriseOperator) : CommentAdapter.Item() {
    override val layoutId: Int = R.layout.item_enterprise_operator
    override val variableId: Int = BR.item
}