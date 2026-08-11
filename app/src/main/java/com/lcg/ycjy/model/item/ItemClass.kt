package com.lcg.ycjy.model.item

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.utils.emptyTo
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.ClassSectionResponse
import com.lcg.ycjy.formatTime

class ItemClass(
    val bean: ClassSectionResponse,
    override val layoutId: Int = R.layout.item_class,
    private val play: (ItemClass) -> Unit
) : CommentAdapter.Item() {
    override val variableId: Int = BR.item
    val time = (bean.videoPlay?.videoMeta?.duration ?: 0f).toInt().formatTime
    val duration = "时长：${(bean.videoPlay?.videoMeta?.duration ?: 0).toInt()}分钟"
    val teacherName = "讲师：${bean.classTeacher?.name emptyTo "未知"}"
    fun click(v: View?) {
        play(this)
    }
}