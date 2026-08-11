package com.lcg.ycjy.model.category

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.detail.ProductActivity
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.bean.Tag
import com.lcg.ycjy.getProductCategoryByPid
import com.lcg.ycjy.getProductList
import com.lcg.ycjy.model.AbstractPage
import com.lcg.ycjy.model.item.ItemProduct
import com.lcg.ycjy.model.item.ItemTagAct

class Product(activity: BaseActivity, private val category: Category) :
    AbstractPage<ItemProduct>(activity) {
    @get:Bindable
    var doubleFlag = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.doubleFlag)
            resetPage()
            load()
        }

    @get:Bindable
    var sortOrderByTime = -1
        set(value) {
            field = value
            notifyPropertyChanged(BR.sortOrderByTime)
        }

    @get:Bindable
    val tags = arrayListOf<ItemTagAct>()

    @get:Bindable
    var showTags: Boolean = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.showTags)
            if (value && tags.size < 2) {
                getProductCategoryByPid(category.id) {
                    it.mapTo(tags) { createTag(it) }
                    notifyPropertyChanged(BR.tags)
                }
            }
        }

    @get:Bindable
    var currentTag = Tag(tagName = "全部")
        set(value) {
            field = value
            notifyPropertyChanged(BR.currentTag)
        }

    init {
        titleText = category.name ?: ""
        tags.add(createTag(currentTag))
        tags.first().click(null)
    }

    private fun createTag(tag: Tag) = ItemTagAct(R.layout.item_tag_act_check, tag) {
        currentTag = it.tag
        tags.forEach { i -> i.check = i == it }
        resetPage()
        load()
    }

    override fun resetPage() {
        super.resetPage()
        showTags = false
    }

    override fun onLoad() {
        (if (page == 1) this else null).getProductList(
            ++page,
            category.id,
            currentTag.id,
            doubleFlag,
            sortOrderByTime = sortOrderByTime.takeIf { it == 0 || it == 1 }
        ) {
            handlePage(it) { p ->
                ItemProduct(p, R.layout.item_product_1) {
                    ProductActivity.start(activity!!, p)
                }
            }
        }
    }

    fun clickTime(v: View?) {
        sortOrderByTime = if (sortOrderByTime == 1) 0 else 1
        resetPage()
        load()
    }
}