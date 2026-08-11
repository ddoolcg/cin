package com.lcg.ycjy.model

import androidx.lifecycle.LifecycleOwner
import com.lcg.mylibrary.BaseActivity
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.ListActivity
import com.lcg.ycjy.focusUser
import com.lcg.ycjy.model.item.ItemUser

class FocusUserList(activity: BaseActivity) : ListActivity.ListViewModel(activity) {
    init {
        title.titleText = "我的关注"
    }

    override fun onStart(owner: LifecycleOwner) {
        activity.focusUser {
            transform(it.list) {
                val name: String?
                val tip: String?
                when (it.userRole) {
                    "10" -> {
                        name = it.enterpriseName
                        tip =
                            "评级：${it.enterpriseGrade} ${it.enterpriseTypeValue}"
                    }
                    "20" -> {
                        name = it.realName
                        tip = "${it.certificationText} ${it.enterpriseName ?: ""}"
                    }
                    else -> {
                        name = it.enterpriseName
                        tip = it.certificationText
                    }
                }
                ItemUser(
                    activity,
                    it.fuid ?: it.uid,
                    it.avatar,
                    it.userRole,
                    name,
                    tip,
                    layoutId = R.layout.item_user_by_my_focus
                ).also { it.focus = true }
            }
        }
    }
}