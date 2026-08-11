package com.lcg.ycjy.model

import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.adapter.FooterTool
import com.lcg.ycjy.bean.Page

/**分页数据抽象*/
abstract class AbstractPage<R : CommentAdapter.Item>(activity: BaseActivity) :
    BaseObservableMe(activity) {
    @get:Bindable
    val items = arrayListOf<R>()
    internal var page: Int = 0
    private val footer = FooterTool {
        load()
    }
    val adapter = CommentAdapter(items, footer)

    /**联网加载数据*/
    internal abstract fun onLoad()

    /**重置分页*/
    open fun resetPage() {
        page = 0
    }

    /**加载数据*/
    fun load() {
        if (page == 0)
            footer.setStatus(FooterTool.Status.LOADING)
        else
            footer.setStatus(FooterTool.Status.LOADING)
        onLoad()
    }

    /**处理返回的分页*/
    open fun <T> handlePage(it: Page<T>?, transform: (T) -> R) {
        page = it?.page ?: 1
        if (it == null) {
            footer.setStatus(FooterTool.Status.ENABLE)
        } else {
            when {
                it.totalPage == 0 -> footer.setStatus(FooterTool.Status.NO)
                page == it.totalPage -> footer.setStatus(FooterTool.Status.DISABLE)
                else -> footer.setStatus(FooterTool.Status.ENABLE)
            }
            val size = items.size
            if (page == 1) items.clear()
            it.list?.mapTo(items, transform)
            if (page == 1) {
                notifyPropertyChanged(BR.items)
                adapter.notifyDataSetChanged()
            } else if (!it.list.isNullOrEmpty()) {
                adapter.notifyItemRangeInserted(size, it.list?.size ?: 0)
            }
        }
    }
}