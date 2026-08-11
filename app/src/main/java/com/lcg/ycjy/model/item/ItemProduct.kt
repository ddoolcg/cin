package com.lcg.ycjy.model.item

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Product

/**
 * 产品
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ItemProduct(
    val bean: Product,
    override val layoutId: Int = R.layout.item_product,
    private val click: (ItemProduct) -> Unit
) : CommentAdapter.Item() {
    override val variableId: Int = BR.item

    @get:Bindable
    var flag = bean.applyStatus == 4
        set(value) {
            field = value
            notifyPropertyChanged(BR.flag)
        }
    val tags = arrayListOf<ItemTag>()

    init {
        bean.cateName?.split(".")?.lastOrNull { it.isNotEmpty() }?.let {
            tags.add(ItemTag(it))
        }
    }

    fun click(v: View?) {
        click.invoke(this)
    }
}
