package com.lcg.ycjy.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.viewpager.widget.PagerAdapter
import com.lcg.ycjy.DataBindingAdapter
import com.lcg.ycjy.R
import com.lcg.ycjy.addViewSafe

/**
 * 轮播图
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class ImagePagerAdapter(
    context: Context,
    private val urls: ArrayList<String>,
    click: ((Int) -> Unit)? = null
) : PagerAdapter() {
    private val images = arrayListOf<ImageView>()

    init {
        repeat(4) {
            images.add(ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_XY
                if (click != null) {
                    setOnClickListener { v ->
                        (v.getTag(R.id.iv) as? Int)?.let { click(it) }
                    }
                }
            })
        }
    }

    override fun getCount(): Int = if (urls.size > 1) Int.MAX_VALUE else urls.size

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
        val image = images[position % 4]
        container.addViewSafe(image)
        //
        val count = urls.size
        if (count > 0) {
            val i = position % count
            image.setTag(R.id.iv, i)//用id是为了解决数据刷新的问题
            DataBindingAdapter.loadIconNo(image, urls[i])
        } else {
            image.setTag(R.id.iv, null)
            image.setImageDrawable(null)
        }
        return image
    }
}