package com.lcg.ycjy

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.*
import com.lcg.processor.Route
import com.lcg.ycjy.activity.AuthorActivity
import com.lcg.ycjy.activity.MainActivity
import com.lcg.ycjy.activity.PermissionsTipActivity
import com.lcg.ycjy.databinding.ActivityGuideBinding
import com.lcg.ycjy.databinding.LayoutGuideBinding

class GuideActivity : BaseActivity() {
    /**是否是scheme方式打开*/
    private var isScheme = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val screen = installSplashScreen()
        screen.setOnExitAnimationListener { p ->
            //外部路由
            val data = intent.data
            val names = data?.queryParameterNames
            if (intent.scheme != null && !names.isNullOrEmpty()) {
                var path = ""
                for (name in names) {
                    if (!name.startsWith("mw_") && "downloadWhenFailed" != name) {
                        path = name
                        break
                    }
                }
                if (path.isNotEmpty()) {
                    val uri =
                        "promotioncenter://share/$path?id=${data.getQueryParameter(path)}".toUri()
                    if (!Route.start(this, uri)) {
                        UIUtils.showToastSafe("页面不存在！")
                    } else {
                        isScheme = true
                        return@setOnExitAnimationListener
                    }
                }
            }
            //
            if (PreferenceKTX.getBoolean("init", true)) {
                p.remove()
                PermissionsTipActivity.start(this)
                setContentViewBinding<ActivityGuideBinding>(R.layout.activity_guide).let {
                    it.cancel.setOnClickListener { initialization() }
                    it.ok.setOnClickListener { _ -> if (it.vp.currentItem == 3) initialization() }
                    it.vp.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                        override fun onPageScrolled(
                            position: Int,
                            positionOffset: Float,
                            positionOffsetPixels: Int
                        ) {
                        }

                        override fun onPageSelected(position: Int) {
                            val res = when (position) {
                                1 -> R.drawable.ic_guide_2_3
                                2 -> R.drawable.ic_guide_3_3
                                3 -> R.drawable.ic_guide_4_3
                                else -> R.drawable.ic_guide_1_3
                            }
                            it.ok.setImageResource(res)
                        }

                        override fun onPageScrollStateChanged(state: Int) {
                        }

                    })
                    it.vp.adapter = object : PagerAdapter() {
                        val views = arrayListOf<View>()

                        init {
                            repeat(4) {
                                val binding =
                                    layoutInflater.inflateBinding<LayoutGuideBinding>(R.layout.layout_guide)
                                when (it) {
                                    1 -> {
                                        binding.iv1.setImageResource(R.drawable.ic_guide_2_1)
                                        binding.iv2.setImageResource(R.drawable.ic_guide_2_2)
                                    }
                                    2 -> {
                                        binding.iv1.setImageResource(R.drawable.ic_guide_3_1)
                                        binding.iv2.setImageResource(R.drawable.ic_guide_3_2)
                                    }
                                    3 -> {
                                        binding.iv1.setImageResource(R.drawable.ic_guide_4_1)
                                        binding.iv2.setImageResource(R.drawable.ic_guide_4_2)
                                    }
                                    else -> {
                                        binding.iv1.setImageResource(R.drawable.ic_guide_1_1)
                                        binding.iv2.setImageResource(R.drawable.ic_guide_1_2)
                                    }
                                }
                                views.add(binding.root)
                            }
                        }

                        override fun getCount(): Int = views.size

                        override fun isViewFromObject(view: View, `object`: Any): Boolean {
                            return view === `object`
                        }

                        override fun destroyItem(
                            container: ViewGroup,
                            position: Int,
                            `object`: Any
                        ) {
                            container.removeView(`object` as? View)
                        }

                        override fun instantiateItem(container: ViewGroup, position: Int): Any {
                            val image = views[position % 4]
                            container.addViewSafe(image)
                            return image
                        }
                    }
                }
            } else {
                start()
            }
        }
    }

    private fun initialization() {
        start()
    }

    private fun start() {
        if (getToken().isEmpty()) {
            AuthorActivity.start()
        } else {
            startActivity(MainActivity::class.java)
        }
        finish()
    }

    override fun onPause() {
        super.onPause()
        if (isScheme) finish()
    }
}