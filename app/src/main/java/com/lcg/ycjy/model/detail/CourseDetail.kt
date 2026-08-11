package com.lcg.ycjy.model.detail

import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.ycjy.activity.detail.PlayCourseActivity
import com.lcg.ycjy.addCourse
import com.lcg.ycjy.bean.Course
import com.lcg.ycjy.model.item.ItemClass


/**
 * 课程详情
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class CourseDetail(activity: BaseActivity, val course: Course) : BaseObservableMe(activity) {
    val classHour = "课时 ${course.classHour}小时"
    val participationNum = "参与人数 ${course.participationNum ?: 0}人"
    val items = arrayListOf<ItemClass>()

    @get:Bindable
    var favorite: Boolean = course.collection == 1
        set(value) {
            field = value
            course.collection = if (value) 1 else 0
            notifyPropertyChanged(BR.favorite)
        }

    @get:Bindable
    var add: Boolean = course.participation == 1
        set(value) {
            field = value
            course.participation = if (value) 1 else 0
            notifyPropertyChanged(BR.add)
            notifyPropertyChanged(BR.addText)
        }

    @get:Bindable
    val addText: String
        get() = if (add) "已  参  与" else "参 与 课 程"

    init {
        val list = course.classSectionResponseList
        list?.mapTo(items) {
            ItemClass(it) {
                when {
                    !add -> UIUtils.showToastSafe("请先参与课程")
                    else -> PlayCourseActivity.start(activity, course, items.indexOf(it))
                }
            }
        }
    }

    fun favorite(v: View?) {
        favorite = !favorite
        com.lcg.ycjy.favorite(favorite, 4, course.id ?: "") {
            favorite = !favorite
        }
    }

    override fun clickRight(v: View?) {
        addCourse(course.id ?: "") { add = true }
    }
}
