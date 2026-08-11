package com.lcg.ycjy

import android.os.SystemClock
import com.alibaba.fastjson.JSON
import com.lcg.base.AppUpdaterActivity
import com.lcg.base.bean.AppUpdater
import com.lcg.base.bean.CommentData
import com.lcg.base.download
import com.lcg.base.net.Base200Handler
import com.lcg.base.net.DataStyle
import com.lcg.base.net.MyUrl
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.ProgressDialogInterface
import com.lcg.mylibrary.net.FileDownloadHandler
import com.lcg.mylibrary.net.HttpManager
import com.lcg.mylibrary.net.HttpUrl
import com.lcg.mylibrary.utils.L
import com.lcg.mylibrary.utils.PreferenceKTX
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.saveToken
import com.lcg.ycjy.activity.AuthorActivity
import com.lcg.ycjy.activity.MainActivity
import com.lcg.ycjy.bean.Aprprove
import com.lcg.ycjy.bean.Article
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.bean.CategoryType
import com.lcg.ycjy.bean.Course
import com.lcg.ycjy.bean.Enterprise
import com.lcg.ycjy.bean.EnterpriseOperator
import com.lcg.ycjy.bean.FileInfo
import com.lcg.ycjy.bean.MenuUser
import com.lcg.ycjy.bean.Msg
import com.lcg.ycjy.bean.MsgRed
import com.lcg.ycjy.bean.MyCollection
import com.lcg.ycjy.bean.Page
import com.lcg.ycjy.bean.Product
import com.lcg.ycjy.bean.Project
import com.lcg.ycjy.bean.Role
import com.lcg.ycjy.bean.Tag
import com.lcg.ycjy.bean.User
import com.lcg.ycjy.bean.UserEnterpriseResponse
import com.lcg.ycjy.bean.UserInfo
import com.tencent.tinker.lib.tinker.Tinker
import com.tencent.tinker.lib.tinker.TinkerInstaller
import okhttp3.Call
import java.io.File

/**
 * 网络
 *
 * @author lei.chuguang Email:475825657@qq.com
 */
//region APP更新
/** 检查更新 */
fun ProgressDialogInterface?.checkUpdate() {
    val params = hashMapOf<String, String?>(
        "version_code" to BuildConfig.VERSION_CODE.toString(),
        "version_name" to BuildConfig.VERSION_NAME,
        "package_name" to BuildConfig.APPLICATION_ID
    )
    MyUrl("https://ddoolcg.pythonanywhere.com/versions").dataStyle(DataStyle.full)
        .formBody(params).join(this, "检查中...").get<AppUpdater> {
            val operation = this != null
            when (it.importance) {
                AppUpdater.importance_error -> {
                    if (operation)
                        UIUtils.showToastSafe("服务器繁忙！")
                }

                AppUpdater.importance_no -> {
                    if (operation)
                        UIUtils.showToastSafe("您的版本已经是最新版本")
                }

                else -> {
                    AppUpdaterActivity.start(it, operation)
                }
            }
        }
}

private const val checkTinker = "https://ddoolcg.pythonanywhere.com/v2/tinker"
var lastHotUpdateTime = 0L

/**热更新APP*/
fun updateAppHot() {
    val realtime = SystemClock.elapsedRealtime()
    val d = if (BuildConfig.DEBUG) 600000 else 3600000
    if (lastHotUpdateTime > 0 && realtime - lastHotUpdateTime < d) {
        return
    }
    lastHotUpdateTime = realtime
    val context = UIUtils.getContext()
    val packageName = BuildConfig.APPLICATION_ID
    val id = BuildConfig.TINKER_ID
    val tinkerLoadResult = Tinker.with(context).tinkerLoadResultIfPresent
    val ver = tinkerLoadResult?.packageConfig?.get("patchVersion")
    val url = "$checkTinker?app_name=$packageName&id=$id${if (ver == null) "" else "&ver=$ver"}"
    download(
        url, object : FileDownloadHandler() {
            override fun onSuccess(p0: File?) {
                L.e("成功${p0?.path}")
                try {
                    TinkerInstaller.cleanPatch(context)
                } catch (_: Exception) {
                }
                try {
                    TinkerInstaller.onReceiveUpgradePatch(context, p0?.path)
                } catch (_: Exception) {
                }
            }

            override fun onFail(code: Int, t: Throwable?) {
                L.e("更新失败$code")
            }
        }, restart = true
    )
}
//endregion
//region 文件
/**文件上传*/
fun ProgressDialogInterface.upload(
    multipart: File,
    model: String = "user",
    pid: String = "7",
    success: (FileInfo) -> Unit
) {
    val map = hashMapOf<String, Any>("multipart" to multipart, "model" to model, "pid" to pid)
    val call =
        HttpManager.getInstance().upload("${BuildConfig.BASE_URL}/user/upload/image",
            map, object : Base200Handler<FileInfo>() {
                override fun onNetFinish() {
                    dismissProgressDialog()
                }

                override fun onSuccess(data: FileInfo) {
                    success(data)
                }
            })
    showProgressDialog("上传文件中...", call)
}
//endregion
//region 用户-登录注册
/**获取验证码*/
fun ProgressDialogInterface.sendCode(phone: String, success: (String) -> Unit) {
    MyUrl("/sendCode").dataStyle(DataStyle.full).join(this, "发送中...")
        .formBody(hashMapOf("phone" to phone)).get<CommentData<String>> {
            val message = it.message
            if (it.code == 200) {
                if (BuildConfig.DEBUG)
                    success(message)
                else
                    success("")
            } else {
                UIUtils.showToastSafe(message)
            }
        }
}

/**登录*/
private fun HttpUrl.login(success: (User) -> Unit) {
    post<User> {
        saveToken("bearer ${it.token}")
        user = it
        PreferenceKTX.setConfig(user)
        success(it)
    }
}

/**密码登录*/
fun ProgressDialogInterface.login(account: String, password: String, success: (User) -> Unit) {
    MyUrl("/login")
        .join(this)
        .jsonBody("{\"account\": \"${account}\",\"password\": \"${password}\"}")
        .login(success)
}

/**验证码登录*/
fun ProgressDialogInterface.loginMobile(
    account: String,
    captcha: String,
    success: (User) -> Unit
) {
    MyUrl("/login/mobile")
        .join(this)
        .jsonBody("{\"phone\": \"${account}\",\"captcha\": \"${captcha}\"}")
        .login(success)
}

/**第三方登录*/
fun ProgressDialogInterface.loginThird(code: String, type: Int, success: (User?) -> Unit) {
    MyUrl("/login/thirdapp")
        .join(this)
        .jsonBody("{\"third_code\": \"${code}\",\"type\": \"${type}\"}")
        .catchFail { c, _ ->
            val b = c == 210
            if (b) success(null)
            b
        }
        .login(success)
}

/**三方绑定*/
fun ProgressDialogInterface.thirdBind(
    code: String,
    type: Int,
    success: () -> Unit
) {
    MyUrl("/login/thirdbind")
        .join(this)
        .jsonBody("{\"third_code\": \"${code}\",\"type\": \"${type}\",\"uid\":${user?.uid ?: ""}}")
        .post<Unit> { success() }
}

/**三方解绑*/
fun ProgressDialogInterface.thirdUnbind(type: Int, success: () -> Unit) {
    MyUrl("/login/thirdunbind")
        .join(this)
        .jsonBody("{\"type\": \"${type}\",\"uid\":${user?.uid ?: ""}}")
        .post<Unit> { success() }
}

/**登出*/
fun logout() {
    AuthorActivity.start()
    MyUrl("/logout").get<Unit> { _ -> }
}

/**账号注销*/
fun ProgressDialogInterface.userCancellation(success: (Unit) -> Unit) {
    MyUrl("/user/userCancellation").join(this)
        .formBody("uid" to user?.uid)
        .post(success)
}

/**查询角色列表*/
fun ProgressDialogInterface.resetPwd(
    account: String,
    password: String,
    captcha: String,
    success: (Unit) -> Unit
) {
    MyUrl("/resetPwd").join(this)
        .jsonBody("{\"account\": \"${account}\",\"password\": \"${password}\",\"captcha\": \"${captcha}\"}")
        .post(success)
}

/**查询角色列表*/
fun ProgressDialogInterface.queryRoleList(success: (ArrayList<Role>) -> Unit) {
    MyUrl("/queryRoleList").join(this).get(success)
}

/**绑定角色*/
fun ProgressDialogInterface.bindRole(userRole: String, success: (Unit) -> Unit) {
    MyUrl("/bindRole")
        .join(this)
        .jsonBody("{\"phoneNumber\": \"${user?.phone}\",\"userRole\": $userRole}")
        .post(success)
}

/**实名认证接口*/
fun ProgressDialogInterface.userAuth(
    name: String,
    cardId: String,
    success: (Unit) -> Unit
) {
    MyUrl("/userAuth").join(this)
        .jsonBody("{\"phone\":\"${user?.phone}\",\"userID\":\"${cardId}\",\"userName\":\"${name}\"}")
        .post(success)
}
//endregion
//region 用户-完善资料
/**用户审批状态查询*/
fun ProgressDialogInterface.aprproveProgress(success: (Aprprove) -> Unit) {
    MyUrl("/aprproveProgress").join(this).get(success)
}

/**查询所有标签*/
fun ProgressDialogInterface.queryAllTag(success: (ArrayList<Tag>) -> Unit) {
    MyUrl("/queryAllTag").join(this).get(success)
}

/**查询用户标签*/
fun ProgressDialogInterface?.queryUserTag(success: (ArrayList<Tag>) -> Unit) {
    val uid = user?.uid
    if (!uid.isNullOrEmpty()) {
        MyUrl("/queryUserTag?userId=$uid").join(this).catchFail { _, _ -> true }.get(success)
    }
}

/**保存用户标签*/
fun ProgressDialogInterface.saveUserTag(tags: ArrayList<Tag>, success: (Unit) -> Unit) {
    MyUrl("/saveUserTagList").join(this)
        .jsonBody(JSON.toJSONString(hashMapOf("userTagRequestsList" to tags))).post(success)
}

/**企业查询*/
fun ProgressDialogInterface.queryEnterprise(success: (ArrayList<Enterprise>) -> Unit) {
    MyUrl("/queryEnterprise").join(this).get(success)
}

/**查询所属项目信息*/
fun ProgressDialogInterface.queryProject(
    uid: String,
    success: (ArrayList<Project>) -> Unit
) {
    MyUrl("/queryProject").join(this).formBody("enterpriseId" to uid)
        .get(success)
}

/**保存用户*/
fun ProgressDialogInterface.updateUserPerfectInfo(info: UserInfo, success: (Unit) -> Unit) {
    MyUrl("/updateUserPerfectInfo").join(this).jsonBody(JSON.toJSONString(info)).post(success)
}
//endregion
//region 用户-用户中心
/**关注列表*/
fun ProgressDialogInterface.focusUser(success: (Page<UserInfo>) -> Unit) {
    MyUrl("/queryFocusUser").join(this)
        .formBody("limit" to "100", "page" to "1", "uid" to (user?.uid ?: "")).get(success)
}

/**关注*/
fun ProgressDialogInterface.focusUser(fuid: String?, focus: Boolean, success: (Unit) -> Unit) {
    MyUrl("/focusUser").join(this)
        .jsonBody("{\"fuid\":\"${fuid}\",\"status\":${if (focus) 1 else 0},\"uid\":${user?.uid ?: ""}}")
        .post(success)
}

/**获取用户信息*/
fun ProgressDialogInterface.lookUserInfo(success: (UserInfo) -> Unit) {
    MyUrl("/lookUserInfo?uid=${user?.uid}").catchFail { code, _ ->
        val b = code > 1
        if (b) {
            focusUserInfo(user?.uid, success)
        }
        b
    }.join(this).get(success)
}

/**获取用户信息*/
fun BaseActivity.getUserInfo(
    uid: String? = user?.uid ?: "",
    fail: () -> Unit = { },
    success: (UserInfo) -> Unit = { startActivity(MainActivity::class.java);finish() }
) {
    MyUrl("/getUserInfo").join(this).formBody(hashMapOf("uid" to uid))
        .catchFail { _, _ -> fail();false }.get<UserInfo> {
            if (uid == user?.uid) {
                val role = it.userRole
                /* when {
                     role.isNullOrEmpty() || role == "0" -> { //去选角色
                         // TODO: 2023/8/24
                         RoleListActivity.start(this)
                     }
                     it.identification != 1 -> { //去实名认证
                         IdCardActivity.start(this, role)
                     }
                     it.perfect != 1 -> { //去完善信息
                         UserPerfectActivity.start(this, role, true)
                     }
                     it.firstApprove == true && it.auditStatus != 1 -> { //去等待审核
                         AuditStatusActivity.start(this, it.auditStatus != 0)
                     }
                     else -> {
                         success(it)
                     }
                 }*/
                if (role.isNullOrEmpty() || role == "0") {
                    bindRole("20") { _ -> success(it) }
                } else {
                    success(it)
                }
            } else {
                success(it)
            }
        }
}

/**换绑手机号*/
fun ProgressDialogInterface.updateBinding(
    phone: String,
    captcha: String,
    success: () -> Unit
) {
    MyUrl("/update/binding").join(this)
        .jsonBody("{\"phone\": \"${phone}\",\"captcha\": \"${captcha}\"}")
        .post<Unit> { success() }
}

/**换绑手机号*/
fun ProgressDialogInterface.userEdit(
    avatar: String,
    nickname: String,
    success: (Unit) -> Unit
) {
    MyUrl("/user/edit").join(this)
        .jsonBody("{\"avatar\": \"${avatar}\",\"nickname\": \"${nickname}\"}")
        .post(success)
}

/**获取用户信息*/
fun ProgressDialogInterface?.focusUserInfo(id: String?, success: (UserInfo) -> Unit) {
    MyUrl("/focusUserInfo?uid=${user?.uid}&id=$id").join(this).get<UserInfo> {
        if (it.userRole == "10" && it.userEnterpriseResponse == null) {
            enterpriseDetail(id) { enterprise ->
                it.userEnterpriseResponse = enterprise
                success(it)
            }
        } else {
            success(it)
        }
    }
}

/**企业详情*/
fun ProgressDialogInterface?.enterpriseDetail(
    id: String?,
    success: (UserEnterpriseResponse) -> Unit
) {
    MyUrl("/enterprise/detail?uid=${user?.uid}&id=$id").join(this).get(success)
}

/**企业资讯列表*/
fun ProgressDialogInterface.enterpriseArticleList(
    id: String?,
    notice: Boolean,
    success: (Page<Article>) -> Unit
) {
    MyUrl("/article/enterpriseArticleList?&page=1&limit=100&eid=$id&isNotice=${if (notice) 1 else 0}")
        .join(this).get(success)
}

/**经销商列表*/
fun ProgressDialogInterface.getOperatorList(
    id: String?,
    success: (Page<EnterpriseOperator>) -> Unit
) {
    MyUrl("/enterprise/getOperatorList").formBody(
        "limit" to "100",
        "page" to "1",
        "enterpriseId" to id
    ).join(this).get(success)
}

/**用户中心菜单*/
fun menuUser(success: (MenuUser) -> Unit) {
    MyUrl("/menu/user?uid=${user?.uid}").get(success)
}

/**我的收藏
 * @param type 收藏类别（为空或者为0:全部，1：项目，2：产品，3：资讯，4：课程,5:会议）
 * */
fun ProgressDialogInterface?.myCollection(
    type: Int,
    page: Int,
    success: (Page<MyCollection>?) -> Unit
) {
    MyUrl("/myCollection").formBody(
        "limit" to "20",
        "page" to page.toString(),
        "type" to type.toString(),
        "uid" to user?.uid
    ).join(this).catchFail { _, _ -> success(null);false }.get(success)
}
//endregion
//region 通用
/**分类接口
 * @param type 1-项目分类，2-企业类别,3-设计资质,4-开发商资质，5-施工登记资质，7-专家等级资质，8-监管等级资质,9-行业分类，10-课程分类，11-企业性质，12-经营模式，13-厂房性质
 */
fun ProgressDialogInterface?.queryCategory(
    type: Int,
    keywords: String? = null,
    success: (ArrayList<Category>) -> Unit
) {
    val url =
        MyUrl(if (keywords.isNullOrEmpty()) "/ctegory/queryCategory" else "/ctegory/searchCategory")
    url.join(this).formBody(hashMapOf("type" to type.toString(), "searchkey" to keywords))
    url.get(success)
}

/**收藏
 * @param businessType 业务类别（1：项目，2：产品，3：资讯，4：课程, 5:会议）
 */
fun favorite(favorite: Boolean, businessType: Int, id: String, fail: () -> Unit) {
    MyUrl(if (favorite) "/article/saveCollect" else "/article/removeCollect")
        .jsonBody("{\"businessId\":$id,\"businessType\":${businessType},\"status\":${if (favorite) 1 else 0},\"uid\":${user?.uid}}")
        .catchFail { _, _ -> fail();false }.post<Unit> {}
}
//endregion
//region 资讯
/**关注资讯*/
fun ProgressDialogInterface?.focusArticles(page: Int, success: (Page<Article>?) -> Unit) {
    MyUrl("/article/queryCollect").join(this).formBody(
        "limit" to "20",
        "page" to page.toString(),
        "uid" to user?.uid
    ).catchFail { _, _ -> success(null);false }.get(success)
}

/**推荐资讯*/
fun ProgressDialogInterface?.recommendArticles(page: Int, success: (Page<Article>?) -> Unit) {
    MyUrl("/article/queryrecommendCollect").join(this).formBody(
        hashMapOf(
            "limit" to "20",
            "page" to page.toString(),
        )
    ).catchFail { _, _ -> success(null);false }.get(success)
}

/**热门资讯*/
fun ProgressDialogInterface?.hotArticles(page: Int, success: (Page<Article>?) -> Unit) {
    MyUrl("/article/hot/list").join(this).formBody(
        hashMapOf(
            "limit" to "20",
            "page" to page.toString(),
        )
    ).catchFail { _, _ -> success(null);false }.get(success)
}

/**标签资讯*/
fun ProgressDialogInterface?.tagArticles(
    page: Int,
    tagId: String?,
    success: (Page<Article>) -> Unit
) {
    MyUrl("/article/list/article").join(this).formBody(
        hashMapOf(
            "limit" to "20",
            "page" to page.toString(),
            "uid" to user?.uid,
            "tid" to tagId
        )
    ).get(success)
}

/**资讯详情*/
fun ProgressDialogInterface.articleInfo(id: String, success: (Article) -> Unit) {
    val map = hashMapOf("id" to id, "uid" to user?.uid)
    MyUrl("/article/addVisit").formBody(map).get<Unit> { }
    MyUrl("/article/articleInfo").join(this).formBody(map)
        .get(success)
}

/**轮播列表*/
fun ProgressDialogInterface.bannerList(success: (ArrayList<Article>) -> Unit) {
    MyUrl("/article/banner/list").join(this).get(success)
}

/**资讯分类列表*/
fun ProgressDialogInterface?.categoryTypeList(success: (Page<CategoryType>) -> Unit) {
    MyUrl("/article/category/list").join(this).get(success)
}

/**资讯分类查询*/
fun ProgressDialogInterface?.categoryList(cid: String, success: (Page<Article>) -> Unit) {
    MyUrl("/article/getByType").join(this).formBody(hashMapOf("cid" to cid)).get(success)
}

/**分页列表*/
fun ProgressDialogInterface.articleList(cid: String, success: (Page<Article>) -> Unit) {
    MyUrl("/article/list/${cid}").join(this).get(success)
}

/**资讯搜索*/
fun ProgressDialogInterface.articleSearch(
    keywords: String? = null,
    success: (Page<Article>) -> Unit
) {
    MyUrl("/article/search").join(this)
        .jsonBody("{\"articleStatus\":0,\"cid\":\"\",\"enterpirseName\":null,\"keywords\":\"${keywords}\",\"title\":null}")
        .post(success)
}

/**查询关注用户的资讯*/
fun ProgressDialogInterface?.queryUserCollect(uid: String?, success: (Page<Article>) -> Unit) {
    MyUrl("/article/queryUserCollect").join(this).formBody(
        hashMapOf(
            "limit" to "50",
            "page" to "1",
            "uid" to user?.uid,
            "fid" to uid
        )
    ).get(success)
}
//endregion
//region 会议
/**我的会议*/
fun ProgressDialogInterface.queryMyMeeting(status: Int, success: (Page<Article>?) -> Unit) {
    MyUrl("/meeting/queryMyMeeting").join(this).formBody(
        hashMapOf(
            "limit" to "100",
            "page" to "1",
            "uid" to user?.uid,
            "status" to status.toString()
        )
    ).catchFail { _, _ -> success(null);false }.get(success)
}

/**会议详情*/
fun ProgressDialogInterface.meetingInfo(id: String, success: (Article) -> Unit) {
    MyUrl("/article/meetingInfo").join(this).formBody(hashMapOf("id" to id, "uid" to user?.uid))
        .get(success)
}

/**会议详情*/
fun ProgressDialogInterface.attendMeeting(id: String?, success: (Unit) -> Unit) {
    MyUrl("/meeting/attendMeeting").join(this)
        .jsonBody("{\"meetingsId\":$id,\"status\":0,\"uid\":${user?.uid}}")
        .post(success)
}

/**会议搜索*/
fun ProgressDialogInterface.meetingSearch(
    keywords: String? = null,
    success: (Page<Article>) -> Unit
) {
    MyUrl("/article/meetingSearch").join(this)
        .jsonBody("{\"id\":\"\",\"keywords\":\"${keywords}\",\"status\":0,\"title\":\"\"}")
        .post(success)
}

//endregion
//region 项目和产品
/**产品列表*/
fun ProgressDialogInterface.productList(
    id: String?,
    page: Int = -1,
    success: (Page<Product>) -> Unit
) {
    MyUrl("/product/getProductList").join(this).formBody(
        "limit" to if (page < 1) "100" else "20",
        "page" to if (page < 1) "1" else page.toString(),
        "uid" to id
    ).get(success)
}

/**产品详情*/
fun ProgressDialogInterface.productInfo(id: String?, success: (Product) -> Unit) {
    MyUrl("/product/getAuthenticationDetail").join(this).formBody("uid" to user?.uid, "id" to id)
        .get(success)
}

/**项目列表
 * @param scoreStatus 评分状态：1待平分 2：评分中 :3：已评分 4：全部
 */
fun ProgressDialogInterface?.projectList(
    cateId: String? = null,
    scoreStatus: Int = 4,
    page: Int = -1,
    keywords: String? = null,
    uid: String? = null,
    sortOrderByTime: Int? = null,
    sortOrderByScore: Int? = null,
    success: (Page<Project>?) -> Unit
) {
    MyUrl("/project/getProjectList").join(this).formBody(
        "limit" to if (page < 1) "100" else "20",
        "page" to if (page < 1) "1" else page.toString(),
        "uid" to uid,
        "cateId" to cateId,
        "scoreStatus" to scoreStatus.toString(),
        "keywords" to keywords,
        "sortOrderByTime" to sortOrderByTime?.toString(),
        "sortOrderByScore" to sortOrderByScore?.toString(),
    ).catchFail { _, _ -> success(null);false }.get(success)
}

/**项目详情*/
fun ProgressDialogInterface.projectInfo(id: String?, success: (Project) -> Unit) {
    MyUrl("/project/projectInfo").join(this).formBody("uid" to user?.uid, "id" to id).get(success)
}

/**根据产品获取项目*/
fun ProgressDialogInterface?.getRelProject(
    productId: String?,
    page: Int = 0,
    success: (Page<Project>) -> Unit
) {
    MyUrl("/product/getRelProject").join(this).formBody(
        "limit" to if (page < 1) "100" else "20",
        "page" to if (page < 1) "1" else page.toString(),
        "uid" to user?.uid,
        "id" to productId
    ).get(success)
}

/**根据项目获取产品*/
fun ProgressDialogInterface?.getRelProduct(
    projectId: String?,
    page: Int = 0,
    success: (Page<Product>) -> Unit
) {
    MyUrl("/product/getRelProduct").join(this).formBody(
        "limit" to if (page < 1) "100" else "20",
        "page" to if (page < 1) "1" else page.toString(),
        "uid" to user?.uid,
        "id" to projectId
    ).get(success)
}
//endregion

//region 课程
/**查询对应类型标签标签*/
fun getCurriculumTagList(types: ArrayList<String>, success: (ArrayList<Tag>) -> Unit) {
    val s = types.joinToString("&categoryIds=") { it }
    MyUrl("/curriculum/getCurriculumTagList?categoryIds=$s").get(success)
}

/**我的课程标签*/
fun getMyCurriculumTagList(success: (ArrayList<Tag>) -> Unit) {
    MyUrl("/curriculum/getMyCurriculumTagList?uid=${user?.uid}").get(success)
}

/**课程列表*/
fun ProgressDialogInterface?.courses(
    page: Int,
    tags: ArrayList<Tag>,
    categoryId: String? = null,
    title: String? = null,
    success: (Page<Course>?) -> Unit
) {
    val sb = StringBuilder()
    tags.forEach {
        sb.append("&tagIds=").append(it.id)
    }
    MyUrl("/curriculum/list?page=$page&limit=${if (page > 0) 20 else 100}$sb").join(this).formBody(
        "categoryId" to categoryId, "title" to title
    ).catchFail { _, _ -> success(null);false }.get(success)
}

/**我的课程列表*/
fun ProgressDialogInterface?.myCourses(tags: ArrayList<Tag>, success: (ArrayList<Course>) -> Unit) {
    MyUrl("/curriculum/myList?uid=${user?.uid}&tagIds=${tags.joinToString(",") { (it.id ?: 0).toString() }}")
        .join(this).get(success)
}

/**课程详情*/
fun ProgressDialogInterface.courseDetail(id: String, success: (Course) -> Unit) {
    MyUrl("/curriculum/info?id=$id&uid=${user?.uid}").join(this).get(success)
}

/**参加课程*/
fun ProgressDialogInterface.addCourse(id: String, success: (Unit) -> Unit) {
    MyUrl("/curriculum/participation").join(this)
        .jsonBody("{\"curriculumId\":${id},\"uid\":${user?.uid}}")
        .post(success)
}
//endregion

//region 消息
/**消息列表
 * @param type 消息类别（0：全部，1：会议，2：项目，3：产品，4：课程，5：系统））
 */
fun ProgressDialogInterface?.msgList(
    unread: Boolean,
    page: Int,
    type: Int,
    success: (Page<Msg>?) -> Unit
): Call {
    return MyUrl("/message/list")
        .formBody(
            "isRead" to (if (unread) 0 else 2).toString(),
            "limit" to "20",
            "page" to page.toString(),
            "msgType" to type.toString(),
            "uid" to user?.uid
        ).catchFail { _, _ -> success(null);false }.join(this).get(success)
}

/**标记消息已读*/
fun msgRead(id: String?) {
    MyUrl("/message/read").jsonBody("{\"msgId\":\"${id}\",\"uid\":\"${user?.uid}\"}").post<Unit> {}
}

/**消息未读数量*/
fun unreadMsgNum(success: (ArrayList<MsgRed>) -> Unit) {
    MyUrl("/message/unread?uid=${user?.uid}").get(success)
}

/**会议消息回执*/
fun ProgressDialogInterface.meetingsMsgReceipt(
    businessId: String?,
    msgId: String?,
    attendNum: String,
    remark: String,
    success: (Unit) -> Unit
) {
    MyUrl("/message/meetingsMsgReceipt").join(this)
        .jsonBody("{\"attendStatus\":3,\"businessId\":${businessId},\"msgId\":${msgId},\"attendNum\":${attendNum},\"remark\":\"${remark}\",\"uid\":${user?.uid}}")
        .post(success)
}
//endregion

//region 分类
/**产品1 2级分类*/
fun ProgressDialogInterface?.queryProductCategory(success: (ArrayList<Category>) -> Unit) {
    MyUrl("/ctegory/queryProductCategory").join(this).get(success)
}

/**产品3级分类*/
fun ProgressDialogInterface?.getProductCategoryByPid(
    pid: String? = null,
    success: (ArrayList<Tag>) -> Unit
) {
    MyUrl("/ctegory/getProductCategoryByPid?pid=$pid").join(this).get(success)
}

/**产品列表*/
fun ProgressDialogInterface?.getProductList(
    page: Int,
    secondaryCateId: String?,
    threeCateId: String? = null,
    doubleFlag: Boolean = false,
    keywords: String? = null,
    sortOrderByTime: Int? = null,
    success: (Page<Product>?) -> Unit
) {
    val map = hashMapOf(
        "limit" to if (page < 1) "100" else "20",
        "page" to if (page < 1) "1" else page.toString(),
        "secondaryCateId" to secondaryCateId,
        "keywords" to keywords,
        "sortOrderByTime" to sortOrderByTime?.toString(),
    )
    if (!threeCateId.isNullOrEmpty()) map["threeCateId"] = threeCateId
    if (doubleFlag) map["isAuthentication"] = "1"
    MyUrl("/product/getProductList").join(this).formBody(map)
        .catchFail { _, _ -> success(null);false }.get(success)
}

/**企业列表*/
fun ProgressDialogInterface?.queryEnterprisePage(
    page: Int,
    industryCategory: String? = null,
    keywords: String? = null,
    uid: String? = null,
    sortOrderByTime: Int? = null,
    sortOrderByScore: Int? = null,
    success: (Page<Enterprise>?) -> Unit
) {
    MyUrl("/queryEnterprisePage").join(this).formBody(
        "limit" to if (page < 1) "100" else "20",
        "page" to if (page < 1) "1" else page.toString(),
        "industryCategory" to industryCategory,
        "uid" to uid,
        "keywords" to keywords,
        "sortOrderByTime" to sortOrderByTime?.toString(),
        "sortOrderByScore" to sortOrderByScore?.toString(),
    ).catchFail { _, _ -> success(null);false }.get(success)
}

//endregion
