package com.lcg.ycjy.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Enterprise
import com.lcg.ycjy.databinding.ActivityAddEnterpriseBinding
import com.lcg.ycjy.user

class AddEnterpriseActivity : BaseActivity() {
    @AutoField
    var name: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding =
            setContentViewBinding<ActivityAddEnterpriseBinding>(R.layout.activity_add_enterprise)
        binding.et.setText(name)
        binding.model = object : BaseObservableMe(this) {
            init {
                titleText = "新增企业"
            }

            override fun clickRight(v: View?) {
                val enterpriseName = binding.et.text.toString()
                if (enterpriseName.isEmpty()) {
                    UIUtils.showToastSafe(binding.et.hint.toString())
                    return
                }
                //
                activity!!.finish()
                activities.last { it != this@AddEnterpriseActivity }.let {
                    it.setResult(
                        Activity.RESULT_OK,
                        Intent().putExtra(
                            "data",
                            Enterprise(enterpriseName = enterpriseName, uid = user?.uid)
                        )
                    )
                    it.finish()
                }
            }
        }
    }

    companion object {
        fun start(activity: BaseActivity, name: String) {
            val intent = IntentAddEnterpriseActivityBuilder(activity).setName(name).build()
            activity.startActivity(intent)
        }
    }
}