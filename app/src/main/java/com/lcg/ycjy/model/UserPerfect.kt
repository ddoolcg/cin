package com.lcg.ycjy.model

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.base.startActivityForResult
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.isPhone
import com.lcg.ycjy.activity.ListActivity
import com.lcg.ycjy.activity.QueryActivity
import com.lcg.ycjy.activity.UserPerfectActivity
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.bean.Enterprise
import com.lcg.ycjy.bean.Project
import com.lcg.ycjy.bean.UserInfo
import com.lcg.ycjy.getUserInfo
import com.lcg.ycjy.model.item.ItemText
import com.lcg.ycjy.queryCategory
import com.lcg.ycjy.updateUserPerfectInfo
import com.weixin.location.MainActivity


/**
 * 完善信息
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
class UserPerfect(activity: BaseActivity, val user: UserInfo) : BaseObservableMe(activity) {
    //id 60=物业 50=监管 40=专家 31=采购（施工安装） 30=采购（建造使用） 21=企业设计师 20=个人设计师 10=企业
    private val role = when (user.userRole) {
        "21" -> ""
        "40" -> "公司"
        else -> "企业"
    }
    val avatarString = "${role}头像"
    val enterpriseName = "${role}名称"
    val certification = when (user.userRole) {
        "20", "21" -> "设计资质"
        "30" -> "开发商资质"
        "31" -> "施工等级资质"
        "40" -> "级别职称"
        "50" -> "级别"
        else -> ""
    }
    val address = "${role}地址"
    val email = "${role}邮箱"
    val businessCardString = when (user.userRole) {
        "50", "60" -> "  企业名片"
        else -> "  名片"
    }
    val synopsis = "${role}简介"

    @get:Bindable
    var avatar: String? = user.avatar
        set(value) {
            field = value
            user.avatar = value
            notifyPropertyChanged(BR.avatar)
        }

    @get:Bindable
    var businessCard: String? = user.businessCard
        set(value) {
            field = value
            user.businessCard = value
            notifyPropertyChanged(BR.businessCard)
        }

    @get:Bindable
    var addressDetail = user.detail ?: ""
        set(value) {
            field = value
            user.detail = value
            notifyPropertyChanged(BR.addressDetail)
        }

    @get:Bindable
    var enterpriseType: Category? =
        Category(id = user.enterpriseType, name = user.enterpriseTypeValue)
        set(value) {
            field = value
            notifyPropertyChanged(BR.enterpriseType)
            user.enterpriseType = value?.id
            user.enterpriseTypeValue = value?.name
        }

    @get:Bindable
    var enterprise: Enterprise? = Enterprise(
        uid = user.eid,
        enterpriseName = user.enterpriseName,
        enterpriseType = user.enterpriseType,
        enterpriseTypeValue = user.enterpriseTypeValue
    )
        set(value) {
            field = value
            notifyPropertyChanged(BR.enterprise)
            user.enterpriseId = value?.uid
            user.enterpriseName = value?.enterpriseName
            user.enterpriseType = value?.enterpriseType
            user.enterpriseTypeValue = value?.enterpriseTypeValue
        }

    @get:Bindable
    var project: Project? = Project(projectTitle = user.project)
        set(value) {
            field = value
            notifyPropertyChanged(BR.project)
            user.project = value?.projectTitle
        }

    @get:Bindable
    var certificationText: Category? = Category(name = user.certificationText)
        set(value) {
            field = value
            when (user.userRole) {
                "20", "21" -> user.certification = value?.id
                "30" -> user.devCertification = value?.id
                "31" -> user.jobCertification = value?.id
                "40" -> user.jobTitle = value?.id
                "50" -> user.monitorLevel = value?.id
            }
            notifyPropertyChanged(BR.certificationText)
        }

    init {
        titleText = "完善信息"
        //字段enterpriseId 应该传企业用户的id
        user.enterpriseId = user.eid
    }

    /**点击头像*/
    fun clickAvatar(v: View?) {
        (activity as UserPerfectActivity).selectImg(true)
    }

    /**点击资质*/
    fun clickCertification(v: View?) {
        ListActivity.start(
            activity!!,
            Certification::class.java,
            UserPerfectActivity.CODE_CERTIFICATION,
            Bundle().also {
                it.putString("title", certification)
                it.putString("role", user.userRole)
            })
    }

    /**企业*/
    fun clickEnterPrise(v: View?) {
        QueryActivity.start(activity!!, QueryActivity.TYPE_SELECT_ENTERPRISE)
    }

    /**企业类型*/
    fun clickEnterPriseType(v: View?) {
        ListActivity.start(
            activity!!,
            EnterPriseType::class.java,
            UserPerfectActivity.CODE_ENTERPRISE_TYPE
        )
    }

    /**项目*/
    fun clickProject(v: View?) {
        QueryActivity.start(activity!!, QueryActivity.TYPE_SELECT_PROJECT)
    }

    /**地址*/
    fun clickAddress(v: View?) {
        activity!!.startActivityForResult(MainActivity::class.java)
    }

    /**名片*/
    fun clickBusinessCard(v: View?) {
        (activity as UserPerfectActivity).selectImg(false)
    }

    override fun clickLeft(v: View?) {
        activity!!.onBackPressed()
    }

    fun commit(v: View?) {
        when {
            !user.phone.isNullOrEmpty() && !user.phone.isPhone() -> UIUtils.showToastSafe("请输入一个合法的联系方式")
            !user.enterpriseEmail.isNullOrEmpty() && !"^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*\$".toRegex()
                .matches(user.enterpriseEmail ?: "") -> {
                UIUtils.showToastSafe("请输入一个合法的$email")
            }
            else -> updateUserPerfectInfo(user) { activity!!.getUserInfo() }
        }
    }

    class Certification(activity: BaseActivity) : ListActivity.ListViewModel(activity) {
        init {
            title.titleText = bundle?.getString("title") ?: ""
            //3-设计资质 4-开发商资质 5-施工登记资质 7-专家等级资质 8-监管等级资质
            val type = when (bundle?.getString("role")) {
                "20", "21" -> 3
                "30" -> 4
                "31" -> 5
                "40" -> 7
                "50" -> 8
                else -> 0
            }
            activity.queryCategory(type) { list ->
                transform(list) {
                    ItemText(it.name ?: "未知") { _ ->
                        activity.setResult(Activity.RESULT_OK, Intent().putExtra("data", it))
                        activity.finish()
                    }
                }
            }
        }
    }

    class EnterPriseType(activity: BaseActivity) : ListActivity.ListViewModel(activity) {
        init {
            title.titleText = "企业类型"
            activity.queryCategory(2) { list ->
                transform(list) {
                    ItemText(it.name ?: "未知") { _ ->
                        activity.setResult(Activity.RESULT_OK, Intent().putExtra("data", it))
                        activity.finish()
                    }
                }
            }
        }
    }
}