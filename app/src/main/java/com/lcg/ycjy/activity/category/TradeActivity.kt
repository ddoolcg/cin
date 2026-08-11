package com.lcg.ycjy.activity.category

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.databinding.ActivityCategoryTradeBinding
import com.lcg.ycjy.model.category.Trade

/**列表*/
class TradeActivity : BaseActivity() {
    @AutoField
    var category: Category? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (category == null) {
            finish()
            return
        }
        setContentViewBinding<ActivityCategoryTradeBinding>(R.layout.activity_category_trade)
            .model = Trade(this, category!!)
    }

    companion object {
        fun start(activity: BaseActivity, category: Category) {
            val intent = IntentTradeActivityBuilder(activity).setCategory(category).build()
            activity.startActivity(intent)
        }
    }

}
