package com.lcg.ycjy.model.item

import android.graphics.drawable.Drawable
import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.utils.emptyTo
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.detail.UserInfoActivity
import com.lcg.ycjy.bean.UserInfo
import com.lcg.ycjy.userRoleColor
import com.lcg.ycjy.userRoleIcon

class ItemProjectUser(activity: BaseActivity, val user: UserInfo) :
    CommentAdapter.Item(activity) {
    override val layoutId: Int = R.layout.item_project_user
    override val variableId: Int = BR.item
    val userRole = user.userRole
    val icon: Drawable? = userRole.userRoleIcon
    val color = userRole.userRoleColor
    val name = if (userRole == "20") user.realName else user.enterpriseName
    val tip = when (userRole) {
        "10" -> user.enterpriseTypeValue emptyTo "暂无"
        "20" -> "${user.enterpriseName} ${user.certificationText}"
        else -> user.certificationText emptyTo "暂无"
    }
    val score = if (user.scoreStatus == 3) user.score emptyTo "未评分" else "未评分"

    @get:Bindable
    var focus: Boolean = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.focus)
        }

    fun click(v: View?) {
        UserInfoActivity.start(activity!!, user.uid)
    }
}