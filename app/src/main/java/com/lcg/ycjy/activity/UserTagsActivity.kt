package com.lcg.ycjy.activity

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.*
import com.lcg.ycjy.bean.Tag
import com.lcg.ycjy.databinding.ActivityUserTagsBinding
import com.lcg.ycjy.model.item.ItemTagAct

class UserTagsActivity : BaseActivity() {
    @AutoField
    var list: ArrayList<Tag>? = null

    @AutoField
    var userList: ArrayList<Tag>? = null
    private var binding: ActivityUserTagsBinding? = null
    private val myTags = arrayListOf<ItemTagAct>()
    private val myTagsAdapter = CommentAdapter(myTags)
    private val tags = arrayListOf<ItemTagAct>()
    private val tagsAdapter = CommentAdapter(tags)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentViewBinding<ActivityUserTagsBinding>(R.layout.activity_user_tags).also {
            binding = it
            it.model = object : BaseObservableMe(this) {
                init {
                    titleText = "选择标签"
                    rightText = "确定"
                }

                override fun clickRight(v: View?) {
                    val list1 = arrayListOf<Tag>()
                    myTags.forEach {
                        val tag = it.tag
                        if (tag.id != null) {
                            tag.userId = user?.uid
                            list1.add(tag)
                        }
                    }
                    saveUserTag(list1) {
                        finish()
                    }
                }
            }
            //
            list?.forEach { addTag(it) }
            it.rvTags.adapter = tagsAdapter
            //
            myTags.add(ItemTagAct(R.layout.item_tag_act_fixed, Tag(tagName = "关注")) {})
            myTags.add(ItemTagAct(R.layout.item_tag_act_fixed, Tag(tagName = "推荐")) {})
            myTags.add(ItemTagAct(R.layout.item_tag_act_fixed, Tag(tagName = "热门")) {})
            userList?.forEach { addMyTag(it) }
            it.rvMyTags.adapter = myTagsAdapter
            //
            dragHandler(it)
        }
    }

    /***可选标签*/
    private fun addTag(tag: Tag) {
        val size = tags.size
        tags.add(ItemTagAct(R.layout.item_tag_act_add, tag) {
            val indexOf = tags.indexOf(it)
            if (indexOf in 0 until tags.size) {
                tags.removeAt(indexOf)
                binding?.rvTags?.adapter?.notifyItemRemoved(indexOf)
            }
            addMyTag(tag)
        })
        binding?.rvTags?.adapter?.notifyItemInserted(size)
    }

    /**用户标签*/
    private fun addMyTag(tag: Tag) {
        val size = myTags.size
        myTags.add(ItemTagAct(R.layout.item_tag_act_del, tag) {
            val indexOf = myTags.indexOf(it)
            if (indexOf in 0 until myTags.size) {
                myTags.removeAt(indexOf)
                binding?.rvMyTags?.adapter?.notifyItemRemoved(indexOf)
            }
            addTag(tag)
        })
        binding?.rvMyTags?.adapter?.notifyItemInserted(size)
    }

    /** 拖动排序*/
    private fun dragHandler(binding: ActivityUserTagsBinding) {
        ItemTouchHelper(object : ItemTouchHelper.Callback() {
            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                return if (viewHolder.adapterPosition > 1)
                    makeMovementFlags(15, 0) //可上下左右拖动，不可删除
                else
                    makeMovementFlags(0, 0)
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val to = target.adapterPosition
                if (to < 2) return false
                //
                val from = viewHolder.adapterPosition
                if (from == to) return true
                //数据
                var temp: ItemTagAct? = null
                var lastIndex: Int? = null
                (if (from < to) from..to else from downTo to).forEach { index ->
                    if (index == from) {
                        temp = myTags[index]
                    } else {
                        myTags[lastIndex!!] = myTags[index]
                        if (index == to) {
                            myTags[index] = temp!!
                        }
                    }
                    lastIndex = index
                }
                recyclerView.adapter?.notifyItemMoved(from, to)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            }

            override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
                if (actionState != ItemTouchHelper.ACTION_STATE_IDLE) {
                    viewHolder?.itemView?.scaleX = 1.1f
                    viewHolder?.itemView?.scaleY = 1.1f
                }
            }

            override fun clearView(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ) {
                viewHolder.itemView.scaleX = 1f
                viewHolder.itemView.scaleY = 1f
            }
        }).attachToRecyclerView(binding.rvMyTags)
    }

    companion object {
        fun start(activity: BaseActivity) {
            activity.queryAllTag { list ->
                activity.queryUserTag { userList ->
                    userList.forEach {
                        for (item in list) {
                            if (it.id == item.id) {
                                list.remove(item)
                                break
                            }
                        }
                    }
                    if (activities.last() is MainActivity) {
                        val intent = IntentUserTagsActivityBuilder(activity).setList(list)
                            .setUserList(userList).build()
                        activity.startActivity(intent)
                    }
                }
            }
        }
    }
}