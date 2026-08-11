package com.lcg.ycjy.model.detail

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.ycjy.activity.ShareActivity
import com.lcg.ycjy.activity.detail.ProjectActivity
import com.lcg.ycjy.bean.Product
import com.lcg.ycjy.bean.ShareBean
import com.lcg.ycjy.getRelProject
import com.lcg.ycjy.model.item.ItemProject

class ProductDetail(activity: BaseActivity, val product: Product) : BaseObservableMe(activity) {
    @get:Bindable
    val projects = arrayListOf<ItemProject>()
    val doubleFlag = product.applyStatus == 4

    @get:Bindable
    var favorite: Boolean = product.collection == 1
        set(value) {
            field = value
            notifyPropertyChanged(BR.favorite)
            product.collection = if (value) 1 else 0
        }
    var cateName = ""

    init {
        titleText = "产品详情"
        cateName = product.cateNameList?.joinToString(" ") ?: ""
        null.getRelProject(product.id) {
            it.list?.mapTo(projects) {
                ItemProject(it) {
                    ProjectActivity.start(activity, it.bean)
                }
            }
            notifyPropertyChanged(BR.projects)
        }
    }

    override fun clickRight(v: View?) {
        favorite = !favorite
        com.lcg.ycjy.favorite(favorite, 2, product.id ?: "") {
            favorite = !favorite
        }
    }

    fun share(v: View?) {
        ShareActivity.start(
            activity!!, ShareBean(
                product.storeName,
                product.storeInfo,
                product.image,
                "https://bi4nmg.jgmlink.cn/AalV?product=${product.id}"
            )
        )
    }
}