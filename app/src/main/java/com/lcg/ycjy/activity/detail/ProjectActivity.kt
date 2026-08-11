package com.lcg.ycjy.activity.detail

import android.os.Bundle
import com.lcg.annotation.AutoField
import com.lcg.annotation.Route
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityProjectDetailBinding
import com.lcg.ycjy.model.detail.ProjectDetail
import com.lcg.ycjy.projectInfo

/**项目*/
class ProjectActivity : BaseActivity() {
    @AutoField
    var project: com.lcg.ycjy.bean.Project? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (project == null) {
            finish()
            return
        }
        setContentViewBinding<ActivityProjectDetailBinding>(R.layout.activity_project_detail)
            .model = ProjectDetail(this, project!!)
    }

    companion object {
        fun start(activity: BaseActivity, project: com.lcg.ycjy.bean.Project) {
            start(activity, project.id)
        }

        @Route("/project")
        fun start(activity: BaseActivity, id: String?) {
            activity.projectInfo(id) {
                val intent = IntentProjectActivityBuilder(activity).setProject(it).build()
                activity.startActivity(intent)
            }
        }
    }
}
