package com.lcg.ycjy.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lcg.mylibrary.BaseFragment
import com.lcg.mylibrary.utils.inflateBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.FragmentCourseBinding
import com.lcg.ycjy.model.main.Course

@SuppressLint("UseRequireInsteadOfGet")
class CourseFragment : BaseFragment() {
    val model by lazy { Course(activity!!) }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflateBinding<FragmentCourseBinding>(
            R.layout.fragment_course,
            container,
            false
        ).also { it.model = model }.root
    }

    override fun onResume() {
        super.onResume()
        onHiddenChanged(isHidden)
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) {
            model.load()
        }
    }
}