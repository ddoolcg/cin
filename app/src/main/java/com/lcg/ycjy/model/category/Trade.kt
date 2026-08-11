package com.lcg.ycjy.model.category

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.ycjy.activity.detail.UserInfoActivity
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.model.AbstractPage
import com.lcg.ycjy.model.item.ItemEnterprise
import com.lcg.ycjy.queryEnterprisePage

class Trade(activity: BaseActivity, private val category: Category) :
    AbstractPage<ItemEnterprise>(activity) {
    @get:Bindable
    var sortOrderByTime = -1
        set(value) {
            field = value
            notifyPropertyChanged(BR.sortOrderByTime)
        }

    @get:Bindable
    var sortOrderByScore = -1
        set(value) {
            field = value
            notifyPropertyChanged(BR.sortOrderByScore)
        }

    init {
        titleText = category.name ?: ""
        load()
    }

    override fun onLoad() {
        (if (page == 1) this else null).queryEnterprisePage(
            ++page, category.id,
            sortOrderByTime = sortOrderByTime.takeIf { it == 0 || it == 1 },
            sortOrderByScore = sortOrderByScore.takeIf { it == 0 || it == 1 }
        ) {
            handlePage(it) { p ->
                ItemEnterprise(p) {
                    UserInfoActivity.start(activity!!, p.uid)
                }
            }
        }
    }

    fun clickTime(v: View?) {
        sortOrderByScore = -1
        sortOrderByTime = if (sortOrderByTime == 1) 0 else 1
        resetPage()
        load()
    }

    fun clickScore(v: View?) {
        sortOrderByTime = -1
        sortOrderByScore = if (sortOrderByScore == 1) 0 else 1
        resetPage()
        load()
    }
}