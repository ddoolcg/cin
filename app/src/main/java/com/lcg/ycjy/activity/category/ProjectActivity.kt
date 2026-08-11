package com.lcg.ycjy.activity.category

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.databinding.ActivityCategoryProjectBinding
import com.lcg.ycjy.model.category.Project

/**列表*/
class ProjectActivity : BaseActivity() {
    @AutoField
    var category: Category? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (category == null) {
            finish()
            return
        }
        setContentViewBinding<ActivityCategoryProjectBinding>(R.layout.activity_category_project)
            .model = Project(this, category!!)
    }

    companion object {
        fun start(activity: BaseActivity, category: Category) {
            val intent = IntentProjectActivityBuilder(activity).setCategory(category).build()
            activity.startActivity(intent)
        }
    }

}
