package com.lcg.ycjy.activity.category

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.databinding.ActivityCategoryProductBinding
import com.lcg.ycjy.model.category.Product

/**列表*/
class ProductActivity : BaseActivity() {
    @AutoField
    var category: Category? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (category == null) {
            finish()
            return
        }
        setContentViewBinding<ActivityCategoryProductBinding>(R.layout.activity_category_product).model =
            Product(this, category!!)
    }

    companion object {
        fun start(activity: BaseActivity, category: Category) {
            val intent = IntentProductActivityBuilder(activity).setCategory(category).build()
            activity.startActivity(intent)
        }
    }

}
