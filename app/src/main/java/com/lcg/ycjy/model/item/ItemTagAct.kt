package com.lcg.ycjy.model.item

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.ycjy.bean.Tag

/**
 * 用户标签
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ItemTagAct(
    override val layoutId: Int,
    val tag: Tag,
    private val click: (ItemTagAct) -> Unit
) : CommentAdapter.Item() {
    override val variableId: Int = BR.item

    @get:Bindable
    var check = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.check)
        }

    fun click(v: View?) {
        check = !check
        click.invoke(this)
    }
}
