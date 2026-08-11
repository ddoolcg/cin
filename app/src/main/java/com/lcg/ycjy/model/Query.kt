package com.lcg.ycjy.model

import android.app.Activity
import android.content.Intent
import android.view.KeyEvent
import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.*
import com.lcg.ycjy.activity.AddEnterpriseActivity
import com.lcg.ycjy.activity.QueryActivity
import com.lcg.ycjy.activity.detail.ProductActivity
import com.lcg.ycjy.activity.detail.ProjectActivity
import com.lcg.ycjy.activity.detail.UserInfoActivity
import com.lcg.ycjy.adapter.SpinnerAdapter
import com.lcg.ycjy.bean.Page
import com.lcg.ycjy.model.item.ItemArticle
import com.lcg.ycjy.model.item.ItemEnterprise
import com.lcg.ycjy.model.item.ItemProduct
import com.lcg.ycjy.model.item.ItemProject
import com.lcg.ycjy.model.main.ItemCourse


class Query(activity: BaseActivity, val type: Int) : BaseObservableMe(activity) {
    val hint = when (type) {
        QueryActivity.TYPE_SELECT_PROJECT -> "请输入项目名"
        QueryActivity.TYPE_SELECT_ENTERPRISE -> "请输入企业名称"
        else -> "搜索关键字"
    }

    @get:Bindable
    var keyword = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.keyword)
        }

    @get:Bindable
    var empty = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.empty)
        }

    @get:Bindable
    val items = arrayListOf<CommentAdapter.Item>()

    @get:Bindable
    var selection = 0
        set(value) {
            field = value
            notifyPropertyChanged(BR.selection)
            items.clear()
            notifyPropertyChanged(BR.items)
        }
    val adapter = SpinnerAdapter(activity, arrayListOf("产品", "项目", "行业"))
    fun ok(v: View, keyCode: Int, event: KeyEvent): Boolean {
        return if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP) {
            query(v)
            true
        } else {
            false
        }
    }

    fun query(v: View?) {
        UIUtils.hideInputMethodManager(activity!!)
        if (keyword.isNotEmpty()) {
            when (type) {
                QueryActivity.TYPE_ARTICLE -> {
                    articleSearch(keyword) {
                        items.clear()
                        it.list?.mapTo(items) { ItemArticle(activity!!, it) }
                        notifyPropertyChanged(BR.items)
                        empty = items.isEmpty()
                    }
                }
                QueryActivity.TYPE_CATEGORY -> {
                    when (selection) {
                        0 -> { //产品
                            getProductList(0, null, keywords = keyword) {
                                handlePage(it) { p ->
                                    ItemProduct(p, R.layout.item_product_1) {
                                        ProductActivity.start(activity!!, p)
                                    }
                                }
                            }
                        }
                        1 -> { //项目
                            projectList(keywords = keyword, page = 0) {
                                handlePage(it) { p ->
                                    ItemProject(p, R.layout.item_project_1) {
                                        ProjectActivity.start(activity!!, p)
                                    }
                                }
                            }
                        }
                        2 -> { //行业
                            queryEnterprisePage(0, keywords = keyword) {
                                handlePage(it) { p ->
                                    ItemEnterprise(p) {
                                        UserInfoActivity.start(activity!!, p.uid)
                                    }
                                }
                            }
                        }
                    }
                }
                QueryActivity.TYPE_COURSE -> {
                    courses(0, arrayListOf(), null, keyword) {
                        handlePage(it) { ItemCourse(activity!!, it) }
                    }
                }
                QueryActivity.TYPE_SELECT_PROJECT -> {
                    projectList(keywords = keyword, page = 0) {
                        handlePage(it) { p ->
                            ItemProject(p) {
                                activity!!.setResult(
                                    Activity.RESULT_OK,
                                    Intent().putExtra("data", p)
                                )
                                activity.finish()
                            }
                        }
                    }
                }
                QueryActivity.TYPE_SELECT_ENTERPRISE -> {
                    queryEnterprisePage(0, keywords = keyword) {
                        handlePage(it) { p ->
                            ItemEnterprise(p) {
                                activity!!.setResult(
                                    Activity.RESULT_OK,
                                    Intent().putExtra("data", p)
                                )
                                activity.finish()
                            }
                        }
                    }
                }
            }
        } else {
            clickLeft(null)
        }
    }

    /**处理返回的分页*/
    private fun <T, R : CommentAdapter.Item> handlePage(it: Page<T>?, transform: (T) -> R) {
        items.clear()
        it?.list?.mapTo(items, transform)
        notifyPropertyChanged(BR.items)
        empty = items.isEmpty()
    }

    /**添加一个企业*/
    fun addEnterprise(v: View) {
        AddEnterpriseActivity.start(activity!!, keyword)
    }
}