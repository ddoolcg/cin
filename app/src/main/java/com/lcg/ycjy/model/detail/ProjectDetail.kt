package com.lcg.ycjy.model.detail

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.ShareActivity
import com.lcg.ycjy.activity.detail.ProductActivity
import com.lcg.ycjy.bean.Project
import com.lcg.ycjy.bean.ShareBean
import com.lcg.ycjy.getRelProduct
import com.lcg.ycjy.model.item.ItemProduct
import com.lcg.ycjy.model.item.ItemProjectUser
import com.lcg.ycjy.model.item.ItemUser

class ProjectDetail(activity: BaseActivity, private val project: Project) :
    BaseObservableMe(activity) {
    val title = project.projectTitle
    val content = project.projectDetails
    val user = ItemUser(
        activity,
        project.uid,
        project.publishIcon,
        project.publishRole,
        project.author,
        project.createTime,
        R.layout.item_user
    ).apply { focus = project.focus == 1 }
    val zj = arrayListOf<ItemProjectUser>()
    val cy = arrayListOf<ItemProjectUser>()

    @get:Bindable
    val products = arrayListOf<ItemProduct>()

    @get:Bindable
    var favorite: Boolean = project.collection == 1
        set(value) {
            field = value
            notifyPropertyChanged(BR.favorite)
            project.collection = if (value) 1 else 0
        }

    init {
        titleText = "项目详情"
        project.projectUserList?.forEach {
            val role = it.userRole
            val itemUser = ItemProjectUser(activity, it)
            if (role == "40") {
                zj.add(itemUser)
            } else {
                cy.add(itemUser)
            }
        }
        null.getRelProduct(project.id) {
            it.list?.mapTo(products) {
                ItemProduct(it) {
                    ProductActivity.start(activity, it.bean)
                }
            }
            notifyPropertyChanged(BR.products)
        }
    }

    override fun clickRight(v: View?) {
        favorite = !favorite
        com.lcg.ycjy.favorite(favorite, 1, project.id ?: "") {
            favorite = !favorite
        }
    }

    fun share(v: View?) {
        ShareActivity.start(
            activity!!,
            ShareBean(
                project.projectTitle,
                project.projectSynopsis,
                project.projectImg,
                "https://bi4nmg.jgmlink.cn/AalV?project=${project.id}"
            )
        )
    }
}