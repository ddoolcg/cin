package com.lcg.ycjy.model.main

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.adapter.FooterTool
import com.lcg.ycjy.*
import com.lcg.ycjy.activity.QueryActivity
import com.lcg.ycjy.activity.detail.CourseActivity
import com.lcg.ycjy.bean.Course
import com.lcg.ycjy.bean.Tag
import com.lcg.ycjy.model.item.ItemRB
import com.lcg.ycjy.model.item.ItemTag
import com.lcg.ycjy.model.item.ItemTagAct

class Course(activity: BaseActivity) : BaseObservableMe(activity) {
    @get:Bindable
    val types = arrayListOf<ItemRB>()

    @get:Bindable
    val tags = arrayListOf<ItemTagAct>()

    @get:Bindable
    val items = arrayListOf<CommentAdapter.Item>()
    private val footer = FooterTool {
        loadList()
    }
    val adapter = CommentAdapter(items, footer)

    @get:Bindable
    var showTags: Boolean = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.showTags)
            if (value) {
                tags.clear()
                notifyPropertyChanged(BR.tags)
                when {
                    types[0].check -> getMyCurriculumTagList(mapTags())
                    types[1].check -> {
                        val list = arrayListOf<String>()
                        types.forEach {
                            val tag = it.tag
                            if (tag != null && tag is String) {
                                list.add(tag)
                            }
                        }
                        getCurriculumTagList(list, mapTags())
                    }
                    else -> getCurriculumTagList(arrayListOf(categoryId ?: ""), mapTags())
                }
            }
        }

    private fun mapTags(): (ArrayList<Tag>) -> Unit = {
        tags.clear()
        it.mapTo(tags) {
            ItemTagAct(R.layout.item_tag_act_check, it) {
                page = 0
                items.clear()
                adapter.notifyDataSetChanged()
                if (types.first().check) {
                    myCourses(getSelectTags()) {
                        it.mapTo(items) { ItemCourse(activity!!, it) }
                        adapter.notifyDataSetChanged()
                        notifyPropertyChanged(BR.items)
                    }
                } else {
                    loadList()
                }
            }
        }
        notifyPropertyChanged(BR.tags)
    }

    init {
        types.add(ItemRB("我的课程", R.layout.item_type) {
            if (it) {
                reset()
                footer.setStatus(FooterTool.Status.NO)
                null.myCourses(getSelectTags()) {
                    it.mapTo(items) { ItemCourse(activity, it) }
                    adapter.notifyDataSetChanged()
                    notifyPropertyChanged(BR.items)
                }
            }
        })
        types.add(ItemRB("全部", R.layout.item_type) {
            if (it) {
                reset()
                categoryId = null
                loadList()
            }
        })
    }

    fun load() {
        if (types.size <= 2) {
            types.first().checkAndCallback(null, true)
            null.queryCategory(10) {
                it.mapTo(types) { type ->
                    ItemRB(type.name ?: "其它", R.layout.item_type) {
                        if (it) {
                            reset()
                            categoryId = type.id
                            loadList()
                        }
                    }.apply { this.tag = type.id }
                }
                notifyPropertyChanged(BR.types)
            }
        }
    }

    private fun reset() {
        page = 0
        items.clear()
        adapter.notifyDataSetChanged()
        showTags = false
        tags.clear()
        notifyPropertyChanged(BR.tags)
    }

    private val selectTags = arrayListOf<Tag>()
    private fun getSelectTags(): ArrayList<Tag> {
        selectTags.clear()
        tags.forEach {
            if (it.check) selectTags.add(it.tag)
        }
        return selectTags
    }

    private var categoryId: String? = null
    private var page: Int = 0

    /**加载列表*/
    private fun loadList() {
        (if (page == 1) this else null).courses(++page, getSelectTags(), categoryId) {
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
                if (page == 1) items.clear()
                it.list?.mapTo(items) { ItemCourse(activity!!, it) }
                if (page == 1) {
                    adapter.notifyDataSetChanged()
                    notifyPropertyChanged(BR.items)
                } else if (!it.list.isNullOrEmpty()) {
                    adapter.notifyItemRangeInserted(size, it.list?.size ?: 0)
                }
            }
        }
    }

    /**查询*/
    fun query(v: View?) {
        QueryActivity.start(activity!!, QueryActivity.TYPE_COURSE)
    }
}

class ItemCourse(activity: BaseActivity, val bean: Course) : CommentAdapter.Item(activity) {
    override val layoutId: Int = R.layout.item_course
    override val variableId: Int = BR.item
    val classHour = "${bean.classHour}小时"
    val participationNum = "${bean.participationNum ?: 0}人"
    val tags = arrayListOf<ItemTag>()

    init {
        bean.categoryList?.mapTo(tags) {
            ItemTag(it.tagName ?: "", R.layout.item_tag1)
        }
    }

    fun click(v: View?) {
        CourseActivity.start(activity!!, bean.id ?: "")
    }
}