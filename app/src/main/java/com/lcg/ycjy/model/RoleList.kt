package com.lcg.ycjy.model

import android.view.View
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.emptyTo
import com.lcg.ycjy.R
import com.lcg.ycjy.activity.IdCardActivity
import com.lcg.ycjy.bean.Role
import com.lcg.ycjy.bindRole
import com.lcg.ycjy.model.item.ItemRB


/**
 * 角色列表
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class RoleList(activity: BaseActivity) : BaseObservableMe(activity) {
    @AutoField
    var list: ArrayList<Role>? = null
    val items = arrayListOf<ItemRB>()

    init {
        list?.mapTo(items) {
            ItemRB(it.roleName emptyTo "未知", R.layout.item_role) {}.apply {
                tag = it
            }
        }
    }

    override fun clickLeft(v: View?) {
        activity!!.onBackPressed()
    }

    fun commit(v: View?) {
        val item = items.firstOrNull { it.check }
        if (item == null) {
            UIUtils.showToastSafe("请选择注册角色")
        } else {
            val userRole = (item.tag as Role).id ?: ""
            bindRole(userRole) {
                IdCardActivity.start(activity!!, userRole)
            }
        }
    }
}