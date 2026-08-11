package com.lcg.ycjy.model.item

import android.graphics.drawable.Drawable
import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.*
import com.lcg.ycjy.activity.detail.UserInfoActivity


class ItemUser(
    activity: BaseActivity,
    private val id: String?,
    val avatar: String?,
    role: String?,
    val name: String? = null,
    val tip: String? = null,
    override val layoutId: Int = R.layout.item_user,
    private val click: (() -> Unit) = { UserInfoActivity.start(activity, id) }
) : CommentAdapter.Item(activity) {
    override val variableId: Int = BR.item
    val icon: Drawable? = role.userRoleIcon
    val color = role.userRoleColor
    val isMe = id == user?.uid

    @get:Bindable
    var focus: Boolean = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.focus)
        }

    fun click(v: View?) {
        click.invoke()
    }

    /**关注*/
    fun focus(v: View?) {
        focusUser(id, !focus) {
            focus = !focus
        }
    }
}