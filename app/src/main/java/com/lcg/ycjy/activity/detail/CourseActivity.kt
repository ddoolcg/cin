package com.lcg.ycjy.activity.detail

import android.os.Bundle
import android.view.View
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Course
import com.lcg.ycjy.courseDetail
import com.lcg.ycjy.databinding.ActivityCourseDetailBinding
import com.lcg.ycjy.model.detail.CourseDetail

class CourseActivity : BaseActivity() {
    @AutoField
    var course: Course? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        if (course == null) {
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        val binding =
            setContentViewBinding<ActivityCourseDetailBinding>(R.layout.activity_course_detail)
        binding.model = CourseDetail(this, course!!)
        //
        val max = UIUtils.getWidth() * 56 / 100
        val h = UIUtils.dip2px(44f)
        binding.sv.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            binding.model?.titleText = if (scrollY > max) "用户信息" else ""
            var i = scrollY + h - max
            if (i < 0) i = 0 else if (i > h) i = h
            findViewById<View>(R.id.title).setBackgroundColor(0x3C424C or ((0XFF * i / h) shl 24))
        }
    }

    companion object {
        fun start(activity: BaseActivity, id: String) {
            activity.courseDetail(id) {
                val intent = IntentCourseActivityBuilder(activity).setCourse(it).build()
                activity.startActivity(intent)
            }
        }
    }
}