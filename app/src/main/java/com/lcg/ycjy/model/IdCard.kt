package com.lcg.ycjy.model

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.ycjy.activity.UserPerfectActivity
import com.lcg.ycjy.userAuth


/**
 * 实名认证
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class IdCard(activity: BaseActivity, private val roleId: String) : BaseObservableMe(activity) {
    @get:Bindable
    var name = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.name)
        }

    @get:Bindable
    var id = ""
        set(value) {
            field = value
            notifyPropertyChanged(BR.id)
        }

    override fun clickLeft(v: View?) {
        activity!!.onBackPressed()
    }

    override fun clickRight(v: View?) {
        userAuth(name, id) {
            UserPerfectActivity.start(activity!!, roleId)
            activity.finish()
        }
    }
}