package com.lcg.ycjy.model.main

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.adapter.FooterTool
import com.lcg.ycjy.*
import com.lcg.ycjy.activity.ListActivity
import com.lcg.ycjy.activity.QueryActivity
import com.lcg.ycjy.activity.UserFocusListArticlesActivity
import com.lcg.ycjy.activity.UserTagsActivity
import com.lcg.ycjy.bean.Article
import com.lcg.ycjy.bean.Page
import com.lcg.ycjy.bean.UserInfo
import com.lcg.ycjy.model.FocusUserList
import com.lcg.ycjy.model.item.ItemArticle
import com.lcg.ycjy.model.item.ItemRB
import com.lcg.ycjy.model.item.ItemUser
import kotlin.math.min

class Home(activity: BaseActivity) : BaseObservableMe(activity) {
    @get:Bindable
    val tags = arrayListOf<ItemRB>()

    @get:Bindable
    val items = arrayListOf<CommentAdapter.Item>()
    private val footer = FooterTool {
        loadList()
    }
    val adapter = CommentAdapter(items, footer)
    private val userFocusList = ItemUserFocusList(activity)
    private var lastHashCode = -1
    fun load() {
        null.queryUserTag {
            val code = it.hashCode()
            if (lastHashCode == code) return@queryUserTag
            lastHashCode = code
            if (it.isEmpty()) tags(null)
            //
            val last = tags.firstOrNull { it.check }?.content
            tags.clear()
            addFixedTags()
            it.mapTo(tags) { tag ->
                ItemRB(tag.tagName ?: "其它", R.layout.item_type) {
                    if (it) {
                        reset()
                        typeId = tag.id
                        loadList()
                    }
                }
            }
            notifyPropertyChanged(BR.tags)
            (tags.firstOrNull { it.content == last } ?: tags.first()).checkAndCallback(null, true)
        }
        //刷新关注用户列表
        focusUser {
            userFocusList.setUsers(it.list ?: arrayListOf())
        }
    }

    /**添加固定的标签*/
    private fun addFixedTags() {
        tags.add(ItemRB("关注", R.layout.item_type) {
            if (it) {
                items.clear()
                adapter.notifyDataSetChanged()
                items.add(userFocusList)
                page = 0
                typeId = "focus"
                loadList()
            }
        })
        tags.add(ItemRB("推荐", R.layout.item_type) {
            if (it) {
                reset()
                typeId = "recommend"
                loadList()
            }
        })
        tags.add(ItemRB("热门", R.layout.item_type) {
            if (it) {
                reset()
                typeId = "hot"
                loadList()
            }
        })
    }

    private fun reset() {
        page = 0
        items.clear()
        adapter.notifyDataSetChanged()
    }

    private var typeId: String? = null
    private var page: Int = 0
    private val successListener = fun(it: Page<Article>?) {
        page = it?.page ?: 0
        if (it == null) {
            footer.setStatus(FooterTool.Status.ENABLE)
        } else {
            when {
                it.totalPage == 0 -> footer.setStatus(FooterTool.Status.NO)
                it.page == it.totalPage -> footer.setStatus(FooterTool.Status.DISABLE)
                else -> footer.setStatus(FooterTool.Status.ENABLE)
            }
            val size = items.size
            it.list?.mapTo(items) { ItemArticle(activity, it) }
            if (page == 1) {
                adapter.notifyDataSetChanged()
                notifyPropertyChanged(BR.items)
            } else if (!it.list.isNullOrEmpty()) {
                adapter.notifyItemRangeInserted(size, it.list?.size ?: 0)
            }
        }
    }

    /**加载列表*/
    private fun loadList() {
        val pdi = if (page == 1) this else null
        when (typeId) {
            "focus" -> pdi.focusArticles(++page, successListener)
            "recommend" -> pdi.recommendArticles(++page, successListener)
            "hot" -> pdi.hotArticles(++page, successListener)
            else -> pdi.tagArticles(++page, typeId, successListener)
        }
    }

    /**查询*/
    fun query(v: View?) {
        QueryActivity.start(activity!!, QueryActivity.TYPE_ARTICLE)
    }

    /**编辑tab*/
    fun tags(v: View?) {
        UserTagsActivity.start(activity!!)
    }
}

class ItemUserFocusList(activity: BaseActivity) : CommentAdapter.Item(activity) {
    override val layoutId: Int = R.layout.item_user_focus_list
    override val variableId: Int = BR.item

    @get:Bindable
    val items = arrayListOf<ItemUser>()
    fun setUsers(users: ArrayList<UserInfo>) {
        items.clear()
        val size = users.size
        for (i in 0 until min(10, size)) {
            val user = users[i]
            items.add(
                ItemUser(
                    activity!!,
                    user.uid,
                    user.avatar,
                    user.userRole,
                    if (user.userRole == "20") user.realName else user.enterpriseName,
                    layoutId = R.layout.item_user_focus
                ) {
                    UserFocusListArticlesActivity.start(activity, users, i)
                }
            )
        }
        if (size > 10) { //全部按钮
            items.add(
                ItemUser(
                    activity!!,
                    null,
                    null,
                    null,
                    layoutId = R.layout.item_user_focus_more
                ) {
                    ListActivity.start(activity, FocusUserList::class.java)
                }
            )
        }
        notifyPropertyChanged(BR.items)
    }
}
