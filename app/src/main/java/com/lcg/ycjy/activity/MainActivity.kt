package com.lcg.ycjy.activity

import android.os.Bundle
import android.widget.RadioButton
import androidx.core.view.isGone
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.*
import com.lcg.ycjy.databinding.ActivityMainBinding
import com.lcg.ycjy.fragment.*

class MainActivity : BaseActivity() {
    private val ids = arrayListOf(R.id.home, R.id.category, R.id.course, R.id.msg, R.id.me)
    private val fragments = arrayListOf(
        HomeFragment(),
        CategoryFragment(),
        CourseFragment(),
        MsgFragment(),
        MeFragment()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = setContentViewBinding<ActivityMainBinding>(R.layout.activity_main)
        binding.vp.adapter = object : FragmentPagerAdapter(
            supportFragmentManager,
            BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT
        ) {
            override fun getCount(): Int = fragments.size
            override fun getItem(position: Int): Fragment = fragments[position]
        }
        binding.vp.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                findViewById<RadioButton>(ids[position]).isChecked = true
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })
        binding.rg.setOnCheckedChangeListener { _, checkedId ->
            if (findViewById<RadioButton>(checkedId).isPressed) {
                val indexOf = ids.indexOf(checkedId)
                binding.vp.setCurrentItem(indexOf, false)
            }
        }
        binding.home.isChecked = true
        //消息红点
        unreadMsgNumMLD.observe(this) {
            val count = it.firstOrNull { it.msgType == 0 }?.noReadCount ?: 0
            binding.tvMsgNum.text = count.toString()
            binding.tvMsgNum.isGone = count == 0
        }
    }

    override fun onStart() {
        super.onStart()
        getUserInfo(fail = { AuthorActivity.start() }) { }
        unreadMsgNum {
            unreadMsgNumMLD.value = it
        }
        updateAppHot()
    }

    override fun onBackPressed() {
        moveTaskToBack(true)
    }
}