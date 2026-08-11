package com.lcg.ycjy.model.category

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.detail.ProjectActivity
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.model.AbstractPage
import com.lcg.ycjy.model.item.ItemProject
import com.lcg.ycjy.projectList

class Project(activity: BaseActivity, private val category: Category) :
    AbstractPage<ItemProject>(activity) {
    @get:Bindable
    var sortOrderByTime=-1
        set(value) {
            field = value
            notifyPropertyChanged(BR.sortOrderByTime)
        }

    @get:Bindable
    var sortOrderByScore=-1
        set(value) {
            field = value
            notifyPropertyChanged(BR.sortOrderByScore)
        }

    init {
        titleText = category.name ?: ""
        load()
    }

    override fun onLoad() {
        (if (page == 1) this else null).projectList(
            cateId = category.id,
            page = ++page,
            sortOrderByTime = sortOrderByTime.takeIf { it == 0 || it == 1 },
            sortOrderByScore = sortOrderByScore.takeIf { it == 0 || it == 1 }
        ) {
            handlePage(it) { p ->
                ItemProject(p, R.layout.item_project_4) {
                    ProjectActivity.start(activity!!, p)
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