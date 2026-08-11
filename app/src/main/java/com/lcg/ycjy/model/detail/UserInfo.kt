package com.lcg.ycjy.model.detail

import android.graphics.drawable.Drawable
import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.library.baseAdapters.BR
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.adapter.CommentAdapter
import com.lcg.mylibrary.utils.emptyTo
import com.lcg.ycjy.*
import com.lcg.ycjy.activity.UserPerfectActivity
import com.lcg.ycjy.activity.detail.ProductActivity
import com.lcg.ycjy.activity.detail.ProjectActivity
import com.lcg.ycjy.bean.UserInfo
import com.lcg.ycjy.model.item.ItemArticle
import com.lcg.ycjy.model.item.ItemEnterpriseOperator
import com.lcg.ycjy.model.item.ItemProduct
import com.lcg.ycjy.model.item.ItemProject

open class UserInfo(activity: BaseActivity, val info: UserInfo) : BaseObservableMe(activity) {
    @AutoField
    var isMe: Boolean? = null
    val showFocus = info.uid != user?.uid
    val userRole = info.userRole
    val icon: Drawable? = userRole.userRoleIcon
    val color = userRole.userRoleColor
    val isEnterprise = userRole == "10"
    val isPerson = userRole == "20"
    val isJG = userRole == "50"
    val isAdmin = userRole == "1"
    val name = if (isPerson) info.realName else info.enterpriseName
    val enterpriseText =
        if (isPerson) info.enterpriseName else "评级：${info.userEnterpriseResponse?.enterpriseGrade}"

    @get:Bindable
    var love: Boolean = info.fucos == 1
        set(value) {
            field = value
            info.focusNum = if (value) {
                (info.focusNum ?: 0) + 1
            } else {
                (info.focusNum ?: 1) - 1
            }
            notifyPropertyChanged(BR.love)
            notifyPropertyChanged(BR.loveCount)
        }
    val certificationText = info.certificationText

    @get:Bindable
    val loveCount: String
        get() = "${info.focusNum ?: 0}人关注"

    @get:Bindable
    val items = arrayListOf<CommentAdapter.Item>()

    var checkId = if (isAdmin) R.id.gg else R.id.info
        set(value) {
            field = value
            items.clear()
            notifyPropertyChanged(BR.items)
            //
            when (value) {
                R.id.gg -> { //公告
                    enterpriseArticleList(info.uid, true) {
                        it.list?.mapTo(items) { ItemArticle(activity!!, it) }
                        notifyPropertyChanged(BR.items)
                    }
                }
                R.id.zx -> { //资讯
                    enterpriseArticleList(info.uid, false) {
                        it.list?.mapTo(items) { ItemArticle(activity!!, it) }
                        notifyPropertyChanged(BR.items)
                    }
                }
                R.id.project -> { //项目
                    projectList(uid = info.uid) {
                        it?.list?.mapTo(items) { p ->
                            ItemProject(p, R.layout.item_project_3) {
                                ProjectActivity.start(activity!!, p)
                            }
                        }
                        notifyPropertyChanged(BR.items)
                    }
                }
                R.id.product -> { //产品
                    productList(info.uid) {
                        it.list?.mapTo(items) { p ->
                            ItemProduct(p, R.layout.item_product_1) {
                                ProductActivity.start(activity!!, p)
                            }
                        }
                        notifyPropertyChanged(BR.items)
                    }
                }
                R.id.jxs -> { //经销商
                    getOperatorList(info.uid) {
                        it.list?.mapTo(items) { ItemEnterpriseOperator(it) }
                        notifyPropertyChanged(BR.items)
                    }
                }
            }
        }
    val infoTitle: String
    val firstDescHint: String
    val firstDesc: String
    val coreTechnology: String

    init {
        when (info.userRole) { //用户角色-10：企业，20：个人设计师，21：企业设计师，30：建造使用采购，31：施工安装采购，40：专家，50：监管，60：物业
            "10" -> {
                infoTitle = "企业信息"
                firstDescHint = ""
                firstDesc = ""
                coreTechnology = ""
            }
            "20", "21" -> {
                infoTitle = "设计师信息"
                firstDescHint = "设计资质"
                firstDesc = info.certificationText emptyTo "/"
                coreTechnology = info.coreTechnology emptyTo "未填写"
            }
            "30" -> {
                infoTitle = "企业信息"
                firstDescHint = "开发商资质"
                firstDesc = info.certificationText emptyTo "/"
                coreTechnology = ""
            }
            "31" -> {
                infoTitle = "采购信息"
                firstDescHint = "施工等级"
                firstDesc = info.certificationText emptyTo "/"
                coreTechnology = ""
            }
            "40" -> {
                infoTitle = "企业信息"
                firstDescHint = "级别职称"
                firstDesc = info.certificationText emptyTo "/"
                coreTechnology = ""
            }
            "50" -> {
                infoTitle = "监管信息"
                firstDescHint = "级别"
                firstDesc = info.certificationText emptyTo "/"
                coreTechnology = ""
            }
            "60" -> {
                infoTitle = "物业信息"
                firstDescHint = "所属项目"
                firstDesc = info.certificationText emptyTo "/"
                coreTechnology = ""
            }
            else -> {
                infoTitle = "信息"
                firstDescHint = ""
                firstDesc = ""
                coreTechnology = ""
            }
        }
    }

    fun clickLove(v: View?) {
        focusUser(info.uid, !love) { love = !love }
    }

    override fun clickRight(v: View?) {
        UserPerfectActivity.start(activity!!)
    }
}