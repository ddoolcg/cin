package com.lcg.image

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isGone
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import com.davemorrissey.labs.subscaleview.ImageSource
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView
import com.lcg.annotation.AutoField
import com.lcg.base.download
import com.lcg.image.databinding.ActivityPreviewBinding
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.net.FileDownloadHandler
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.setContentViewBinding
import java.io.File


class PreviewActivity : BaseActivity() {
    @AutoField
    var index: Int? = null

    @AutoField
    var urls: ArrayList<String>? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (urls.isNullOrEmpty()) {
            finish()
            return
        }
        val binding = setContentViewBinding<ActivityPreviewBinding>(R.layout.activity_preview)
        binding.close.setOnClickListener { finish() }
        binding.left.setOnClickListener {
            val currentItem = binding.vp.currentItem
            if (currentItem > 0) {
                binding.vp.setCurrentItem(currentItem - 1, true)
            } else {
                UIUtils.showToastSafe("没有更多了...")
            }
        }
        binding.right.setOnClickListener {
            val currentItem = binding.vp.currentItem
            if (currentItem < urls!!.size - 1) {
                binding.vp.setCurrentItem(currentItem + 1, true)
            } else {
                UIUtils.showToastSafe("没有更多了...")
            }
        }
        //
        val images = urls!!.map {
            SubsamplingScaleImageView(this).apply { tag = it }
        }
        binding.vp.adapter = object : PagerAdapter() {
            val emptyImage = ImageSource.resource(android.R.drawable.ic_menu_gallery)
            override fun getCount(): Int = images.size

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
                val image = images[position]
                container.addView(image)
                //
                val url = image.tag as String
                if (url.startsWith("http")) {
                    image.setImage(emptyImage)
                    download(url, object : FileDownloadHandler() {
                        override fun onSuccess(file: File?) {
                            image.tag = file
                            image.setImage(ImageSource.uri(Uri.fromFile(file)))
                        }
                    })
                } else {
                    image.setImage(ImageSource.uri(url))
                }
                return image
            }
        }
        binding.vp.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            var isDrag = false
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                if (binding.vp.childCount > 1 && positionOffsetPixels == 0 && isDrag) {
                    UIUtils.showToastSafe("没有更多了...")
                }
            }

            override fun onPageSelected(position: Int) {
                index = position
                binding.index.text = "${position + 1}/${urls!!.size}"
            }

            override fun onPageScrollStateChanged(state: Int) {
                isDrag = state == 1
            }
        })
        val i = index ?: 0
        if (i == 0)
            binding.index.text = "1/${urls!!.size}"
        else
            binding.vp.currentItem = i
        //
        if (urls?.size == 1) {
            binding.left.isGone = true
            binding.right.isGone = true
            binding.index.isGone = true
        }
    }

    companion object {
        fun start(activity: BaseActivity, urls: ArrayList<String>, startIndex: Int) {
            if (startIndex >= urls.size) {
                UIUtils.showToastSafe("预览图片错误")
            } else {
                val build =
                    IntentPreviewActivityBuilder(activity).setIndex(startIndex).setUrls(urls)
                        .build()
                activity.startActivity(build)
            }
        }
    }
}