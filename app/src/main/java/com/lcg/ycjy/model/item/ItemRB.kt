package com.lcg.ycjy.model.item

import android.widget.CompoundButton
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter

/**
 * RadioButton
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ItemRB(
    val content: CharSequence,
    override val layoutId: Int,
    private val checkBack: (Boolean) -> Unit
) : CommentAdapter.Item() {
    override val variableId: Int = BR.item
    var tag: Any? = null

    @get:Bindable
    var check = false
        set(value) {
            field = value
            notifyPropertyChanged(BR.check)
        }

    fun checkAndCallback(cb: CompoundButton?, check: Boolean) {
        if (check != this.check) {
            this.check = check
            checkBack(check)
        }
    }
}