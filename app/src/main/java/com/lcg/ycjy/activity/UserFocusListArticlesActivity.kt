package com.lcg.ycjy.activity

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.UserInfo
import com.lcg.ycjy.bind
import com.lcg.ycjy.databinding.ActivityUserFocusListArticlesBinding
import com.lcg.ycjy.fragment.ArticlesFragment

class UserFocusListArticlesActivity : BaseActivity() {
    @AutoField
    var users: ArrayList<UserInfo>? = null

    @AutoField
    var index: Int? = null
    val fragments = arrayListOf<ArticlesFragment>()
    override fun onCreate(savedInstanceState: Bundle?) {
        if (users.isNullOrEmpty()) {
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        val binding =
            setContentViewBinding<ActivityUserFocusListArticlesBinding>(R.layout.activity_user_focus_list_articles)
        binding.back.setOnClickListener { finish() }
        binding.vp.bind(binding.cfi)
        users!!.mapTo(fragments) { ArticlesFragment.newInstance(it.uid) }
        binding.vp.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = fragments.size
            override fun createFragment(position: Int): Fragment {
                return fragments[position]
            }
        }
        binding.cfi.count = users!!.size
        binding.vp.currentItem = index ?: 0
        binding.cfi.setCurrentPosition(binding.vp.currentItem)
    }

    companion object {
        fun start(activity: BaseActivity, users: ArrayList<UserInfo>, index: Int) {
            val intent =
                IntentUserFocusListArticlesActivityBuilder(activity).setUsers(users).setIndex(index)
                    .build()
            activity.startActivity(intent)
        }
    }
}