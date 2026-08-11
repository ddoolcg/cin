package com.lcg.ycjy.model.main

import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseFragment
import com.lcg.ycjy.R
import com.lcg.ycjy.model.AbstractPage
import com.lcg.ycjy.model.item.ItemMsg
import com.lcg.ycjy.msgList
import com.lcg.ycjy.unreadMsgNumMLD

class Msg(val fragment: BaseFragment) : AbstractPage<ItemMsg>(fragment.activity as BaseActivity) {
    @get:Bindable
    var showUnread = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.showUnread)
            resetPage()
            load()
        }

    @get:Bindable
    var checkedId = R.id.rb_all
        set(value) {
            if (field == value) return
            field = value
            notifyPropertyChanged(BR.checkedId)
            resetPage()
            load()
        }

    //消息数
    @get:Bindable
    var allNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.allNum)
        }

    @get:Bindable
    var meetingNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.meetingNum)
        }

    @get:Bindable
    var projectNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.projectNum)
        }

    @get:Bindable
    var productNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.productNum)
        }

    @get:Bindable
    var courseNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.courseNum)
        }

    @get:Bindable
    var sysNum = "0"
        set(value) {
            field = value
            notifyPropertyChanged(BR.sysNum)
        }

    init {
        unreadMsgNumMLD.observe(fragment) {
            it.forEach {
                val i = it.noReadCount ?: 0
                val string = if (i > 0) {
                    i.toString()
                } else {
                    ""
                }
                when (it.msgType) {
                    0 -> allNum = string
                    1 -> meetingNum = string
                    2 -> projectNum = string
                    3 -> productNum = string
                    4 -> courseNum = string
                    5 -> sysNum = string
                }
            }
        }
    }

    override fun onLoad() {
        (if (page < 1) this else null).msgList(showUnread, page + 1, types[checkedId] ?: 0) {
            handlePage(it) { ItemMsg(activity!!, it) }
        }
    }

    override fun resetPage() {
        super.resetPage()
        items.clear()
        adapter.notifyDataSetChanged()
    }

    companion object {
        private val types = hashMapOf(
            R.id.rb_all to 0,
            R.id.rb_meeting to 1,
            R.id.rb_project to 2,
            R.id.rb_product to 3,
            R.id.rb_course to 4,
            R.id.rb_sys to 5
        )
    }
}