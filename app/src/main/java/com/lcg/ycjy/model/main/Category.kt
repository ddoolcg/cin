package com.lcg.ycjy.model.main

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.QueryActivity
import com.lcg.ycjy.activity.category.ProductActivity
import com.lcg.ycjy.activity.category.ProjectActivity
import com.lcg.ycjy.activity.category.TradeActivity
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.model.item.ItemText
import com.lcg.ycjy.queryCategory
import com.lcg.ycjy.queryProductCategory

class Category(activity: BaseActivity) : BaseObservableMe(activity) {
    private val items = arrayListOf<CommentAdapter.Item>()
    val adapter = CommentAdapter(items)
    var lastHashCode = 0
    private fun breakHash(list: ArrayList<*>): Boolean {
        val code = list.hashCode()
        if (code == lastHashCode) return true
        lastHashCode = code
        return false
    }

    @get:Bindable
    var checkId = R.id.rb_product
        set(value) {
            if (field != value) {
                items.clear()
                adapter.notifyDataSetChanged()
            }
            field = value
            notifyPropertyChanged(BR.checkId)
            when (value) {
                R.id.rb_product -> {
                    null.queryProductCategory { list ->
                        if (breakHash(list)) return@queryProductCategory
                        items.clear()
                        list.forEach {
                            items.add(ItemText(it.name ?: "", R.layout.item_grid_title))
                            it.child?.mapTo(items) {
                                ItemProduct(activity!!, it)
                            }
                        }
                        adapter.notifyDataSetChanged()
                    }
                }
                R.id.rb_project -> {
                    null.queryCategory(1) { list ->
                        if (breakHash(list)) return@queryCategory
                        items.clear()
                        list.mapTo(items) { ItemProject(activity!!, it) }
                        adapter.notifyDataSetChanged()
                    }
                }
                R.id.rb_trade -> {
                    null.queryCategory(9) { list ->
                        if (breakHash(list)) return@queryCategory
                        items.clear()
                        list.forEach {
                            items.add(ItemText(it.name ?: "", R.layout.item_category_trade_type))
                            it.child?.forEach { c ->
                                items.add(ItemText(c.name ?: "", R.layout.item_category_trade) {
                                    TradeActivity.start(activity!!, c)
                                })
                            }
                        }
                        adapter.notifyDataSetChanged()
                    }
                }
            }
        }

    fun load() {
        checkId = checkId
    }

    fun query(v: View) {
        QueryActivity.start(activity!!, QueryActivity.TYPE_CATEGORY)
    }

    class ItemProduct(activity: BaseActivity, val bean: Category) :
        CommentAdapter.Item(activity) {
        override val layoutId: Int = R.layout.item_category_product
        override val variableId: Int = BR.item
        fun click(v: View?) {
            ProductActivity.start(activity!!, bean)
        }
    }

    class ItemProject(activity: BaseActivity, val bean: Category) : CommentAdapter.Item(activity) {
        override val layoutId: Int = R.layout.item_category_project
        override val variableId: Int = BR.item
        fun click(v: View?) {
            ProjectActivity.start(activity!!, bean)
        }
    }
}