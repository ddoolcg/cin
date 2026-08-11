package com.lcg.ycjy.activity.detail

import android.os.Bundle
import androidx.core.view.isVisible
import com.lcg.annotation.AutoField
import com.lcg.annotation.Route
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.adapter.ImagePagerAdapter
import com.lcg.ycjy.bean.Product
import com.lcg.ycjy.bind
import com.lcg.ycjy.databinding.ActivityProductDetailBinding
import com.lcg.ycjy.model.detail.ProductDetail
import com.lcg.ycjy.productInfo

class ProductActivity : BaseActivity() {
    @AutoField
    var product: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (product == null) {
            finish()
            return
        }
        setContentViewBinding<ActivityProductDetailBinding>(R.layout.activity_product_detail).let {
            it.model = ProductDetail(this, product!!)
            it.vp.bind(it.cfi)
            val list = arrayListOf<String>()
            product!!.image?.split(",")?.forEach {
                if (it.isNotEmpty()) {
                    list.add(it)
                }
            }
            it.vp.adapter = ImagePagerAdapter(this, list)
            it.cfi.count = list.size
            it.vp.currentItem = 0
            it.cfi.setCurrentPosition(it.vp.currentItem)
            it.cfi.isVisible = list.size > 1
        }
    }

    companion object {
        fun start(activity: BaseActivity, product: Product) {
            start(activity, product.id)
        }

        @Route("/product")
        fun start(activity: BaseActivity, id: String?) {
            activity.productInfo(id) {
                val intent = IntentProductActivityBuilder(activity).setProduct(it).build()
                activity.startActivity(intent)
            }
        }
    }
}
