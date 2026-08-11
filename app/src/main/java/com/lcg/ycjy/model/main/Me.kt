package com.lcg.ycjy.model.main

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import androidx.databinding.Bindable
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.adapter.FooterTool
import com.lcg.mylibrary.utils.emptyTo
import com.lcg.ycjy.*
import com.lcg.ycjy.activity.ListActivity
import com.lcg.ycjy.activity.UserPerfectActivity
import com.lcg.ycjy.activity.detail.ProductActivity
import com.lcg.ycjy.activity.detail.ProjectActivity
import com.lcg.ycjy.activity.detail.UserInfoActivity
import com.lcg.ycjy.activity.me.AboutActivity
import com.lcg.ycjy.activity.me.MessageNotificationActivity
import com.lcg.ycjy.activity.me.SettingActivity
import com.lcg.ycjy.bean.Article
import com.lcg.ycjy.bean.Product
import com.lcg.ycjy.model.FocusUserList
import com.lcg.ycjy.model.item.ItemArticle
import com.lcg.ycjy.model.item.ItemProduct
import com.lcg.ycjy.model.item.ItemProject
import com.lcg.ycjy.model.item.ItemRB

class Me(activity: BaseActivity) : BaseObservableMe(activity) {
    @get:Bindable
    var name: String? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.name)
        }

    @get:Bindable
    var avatar: String? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.avatar)
        }

    @get:Bindable
    var icon: Drawable? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.icon)
        }

    @get:Bindable
    var color = 0
        set(value) {
            field = value
            notifyPropertyChanged(BR.color)
        }

    @get:Bindable
    var certification: String? = null
        set(value) {
            field = value
            notifyPropertyChanged(BR.certification)
        }

    @get:Bindable
    var collectionNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.collectionNum)
        }

    @get:Bindable
    var fucosNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.fucosNum)
        }

    @get:Bindable
    var curriculumNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.curriculumNum)
        }

    fun load() {
        null.focusUserInfo(user?.uid) {
            name = it.enterpriseName emptyTo "未知"
            avatar = it.avatar
            icon = it.userRole.userRoleIcon
            color = it.userRole.userRoleColor
            certification = it.certificationText
        }
        menuUser {
            collectionNum = (it.collectionNum ?: 0).toString()
            fucosNum = (it.fucosNum ?: 0).toString()
            curriculumNum = (it.curriculumNum ?: 0).toString()
        }
    }

    fun clickMe(v: View?) {
        UserPerfectActivity.start(activity!!)
    }

    fun clickFocus(v: View?) {
        ListActivity.start(activity!!, FocusUserList::class.java)
    }

    fun clickFavorite(v: View?) {
        ListActivity.start(activity!!, Collection::class.java)
    }

    fun clickCourse(v: View?) {
        ListActivity.start(activity!!, Course::class.java)
    }

    fun clickProject(i: Int) {
        ListActivity.start(
            activity!!,
            Project::class.java,
            bundle = Bundle().also { it.putInt("index", i) })
    }

    fun clickMeeting(i: Int) {
        ListActivity.start(
            activity!!,
            Meeting::class.java,
            bundle = Bundle().also { it.putInt("index", i) })
    }

    fun clickMessageNotification(v: View?) {
        MessageNotificationActivity.start(activity!!)
    }

    fun clickAbout(v: View?) {
        AboutActivity.start(activity!!)
    }

    fun clickSetting(v: View?) {
        SettingActivity.start(activity!!)
    }

    class Collection(activity: BaseActivity) : ListActivity.ListViewModel(activity) {
        var page: Int = 0
        var type: Int = 0
        private val footer = FooterTool {
            load()
        }
        override var adapter = CommentAdapter(items, footer)

        init {
            title.titleText = "我的收藏"
            tabs.add(ItemRB("全部", R.layout.item_type) {
                if (it) {
                    type = 0
                    resetPage()
                }
            })
            tabs.add(ItemRB("资讯", R.layout.item_type) {
                if (it) {
                    type = 3
                    resetPage()
                }
            })
            tabs.add(ItemRB("产品", R.layout.item_type) {
                if (it) {
                    type = 2
                    resetPage()
                }
            })
            tabs.add(ItemRB("项目", R.layout.item_type) {
                if (it) {
                    type = 1
                    resetPage()
                }
            })
            tabs.add(ItemRB("课程", R.layout.item_type) {
                if (it) {
                    type = 4
                    resetPage()
                }
            })
            tabs.add(ItemRB("会议", R.layout.item_type) {
                if (it) {
                    type = 5
                    resetPage()
                }
            })
            tabs[0].checkAndCallback(null, true)
        }

        /**重置分页*/
        private fun resetPage() {
            page = 0
            load()
        }

        /**加载数据*/
        fun load() {
            if (page == 0)
                footer.setStatus(FooterTool.Status.LOADING)
            else
                footer.setStatus(FooterTool.Status.LOADING)
            activity.myCollection(type, page + 1) {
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
                    //
                    it.list?.forEach {
                        val data = it.data ?: return@forEach
                        //
                        val item = when (it.type) {
                            1 -> {
                                ItemProject(
                                    data.toJavaObject(com.lcg.ycjy.bean.Project::class.java),
                                    R.layout.item_project_1
                                ) {
                                    ProjectActivity.start(activity, it.bean)
                                }
                            }
                            2 -> {
                                ItemProduct(
                                    data.toJavaObject(Product::class.java),
                                    R.layout.item_product_1
                                ) {
                                    ProductActivity.start(activity, it.bean)
                                }
                            }
                            3 -> {
                                ItemArticle(activity, data.toJavaObject(Article::class.java))
                            }
                            4 -> {
                                ItemCourse(
                                    activity,
                                    data.toJavaObject(com.lcg.ycjy.bean.Course::class.java)
                                )
                            }
                            else -> {
                                ItemArticle(activity, data.toJavaObject(Article::class.java))
                            }
                        }
                        items.add(item)
                    }
                    //
                    if (page == 1) {
                        notifyPropertyChanged(androidx.databinding.library.baseAdapters.BR.items)
                        adapter.notifyDataSetChanged()
                    } else if (!it.list.isNullOrEmpty()) {
                        adapter.notifyItemRangeInserted(size, it.list?.size ?: 0)
                    }
                }
            }
        }
    }

    class Course(activity: BaseActivity) : ListActivity.ListViewModel(activity) {
        init {
            title.titleText = "课程"
            activity.myCourses(arrayListOf()) {
                transform(it) { ItemCourse(activity, it) }
            }
        }
    }

    class Project(activity: BaseActivity) : ListActivity.ListViewModel(activity) {
        init {
            title.titleText = "项目"
            //
            tabs.add(ItemRB("待评分", R.layout.item_type) {
                if (it) load(1)
            })
            tabs.add(ItemRB("评分中", R.layout.item_type) {
                if (it) load(2)
            })
            tabs.add(ItemRB("已评分", R.layout.item_type) {
                if (it) load(3)
            })
            tabs.add(ItemRB("全部", R.layout.item_type) {
                if (it) load(4)
            })
            //
            val index = bundle?.getInt("index") ?: 0
            tabs[(index + 3) % 4].checkAndCallback(null, true)
        }

        fun load(type: Int) {
            activity.projectList(scoreStatus = type, uid = user?.uid) {
                transform(it?.list) {
                    ItemProject(it) { ProjectActivity.start(activity, it.bean) }
                }
            }
        }
    }

    class Meeting(activity: BaseActivity) : ListActivity.ListViewModel(activity) {
        init {
            title.titleText = "会议"
            //
            tabs.add(ItemRB("待回执", R.layout.item_type) {
                if (it) load(1)
            })
            tabs.add(ItemRB("待参会", R.layout.item_type) {
                if (it) load(2)
            })
            tabs.add(ItemRB("已结束", R.layout.item_type) {
                if (it) load(3)
            })
            tabs.add(ItemRB("全部", R.layout.item_type) {
                if (it) load(0)
            })
            //
            val index = bundle?.getInt("index") ?: 0
            tabs[(index + 3) % 4].checkAndCallback(null, true)
        }

        fun load(type: Int) {
            activity.queryMyMeeting(type) {
                transform(it?.list) {
                    ItemArticle(activity, it.apply { cid = "5" })
                }
            }
        }
    }
}