package com.lcg.ycjy.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import androidx.core.net.toFile
import androidx.core.net.toUri
import com.amap.api.services.core.PoiItem
import com.lcg.annotation.AutoField
import com.lcg.base.getRequestCode
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.PermissionsActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.saveToken
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.*
import com.lcg.ycjy.bean.Category
import com.lcg.ycjy.bean.Enterprise
import com.lcg.ycjy.bean.Project
import com.lcg.ycjy.bean.UserInfo
import com.lcg.ycjy.databinding.ActivityUserPerfectBinding
import com.lcg.ycjy.model.UserPerfect
import com.weixin.location.MainActivity
import com.yalantis.ucrop.UCrop
import java.io.File

class UserPerfectActivity : PermissionsActivity() {
    @AutoField
    var user: UserInfo? = null

    @AutoField
    var needLogout: Boolean? = null
    private var model: UserPerfect? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        if (user == null) {
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        model = UserPerfect(this, user!!)
        setContentViewBinding<ActivityUserPerfectBinding>(R.layout.activity_user_perfect)
            .model = model
    }

    override fun onBackPressed() {
        if (needLogout == true)
            saveToken(null)
        super.onBackPressed()
    }

    /**选择图片*/
    fun selectImg(avatar: Boolean) {
        requestPermissions(
            Manifest.permission.CAMERA,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) {
            if (it) {
                try {
                    val intent = Intent(Intent.ACTION_PICK, null)
                    intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
                    val packageManager = packageManager
                    // 在系统中查询指定的Activity Action
                    val resolveInfo = packageManager
                        .queryIntentActivities(intent, PackageManager.GET_RESOLVED_FILTER)
                    if (resolveInfo.size > 0) {
                        startActivityForResult(
                            intent,
                            if (avatar) CODE_AVATAR else CODE_BUSINESS_CARD
                        )
                    } else {
                        UIUtils.showToastSafe("未在手机中找到图库，无法修改头像！")
                    }
                } catch (ignored: Exception) {
                }
            } else {
                UIUtils.showToastSafe("获取权限失败！")
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            when (requestCode) {
                CODE_AVATAR -> {
                    val data1 = data?.data
                    if (data1 != null) {
                        val uri = File(cacheDir.path + "${System.currentTimeMillis()}.jpg").toUri()
                        UCrop.of(data1, uri)
                            .withAspectRatio(1f, 1f)
                            .withMaxResultSize(500, 500)
                            .start(this)
                    } else {
                        UIUtils.showToastSafe("生成头像失败")
                    }
                }
                CODE_BUSINESS_CARD -> {
                    val file = data?.data?.getFile()
                    if (file != null) {
                        val filePath = "${cacheDir.path}/${System.currentTimeMillis()}.jpg"
                        ImageUtil.compressImage(
                            file,
                            1000,
                            620,
                            Bitmap.CompressFormat.JPEG,
                            70,
                            filePath
                        )
                        val f = File(filePath)
                        upload(f) {
                            f.delete()
                            model?.businessCard = it.url
                        }
                    } else {
                        UIUtils.showToastSafe("选择失败")
                    }
                }
                CODE_CERTIFICATION -> {
                    model?.certificationText = data?.getSerializableExtra("data") as? Category
                }
                CODE_ENTERPRISE -> {
                    model?.enterprise = data?.getSerializableExtra("data") as? Enterprise
                }
                CODE_ENTERPRISE_TYPE -> {
                    model?.enterpriseType = data?.getSerializableExtra("data") as? Category
                }
                CODE_PROJECT -> {
                    model?.project = data?.getSerializableExtra("data") as? Project
                }
                UCrop.REQUEST_CROP -> {
                    val uri = UCrop.getOutput(data!!)
                    if (uri == null) {
                        UIUtils.showToastSafe("内存不足！")
                    } else {
                        upload(uri.toFile()) {
                            model?.avatar = it.url
                        }
                    }
                }
                MainActivity::class.java.getRequestCode() -> {
                    data?.getParcelableExtra<PoiItem>("PoiItem")?.let {
                        model?.let { model ->
                            model.user.city = it.cityName
                            model.user.cityId = it.cityCode
                            model.user.province = it.provinceName
                            model.user.provinceId = it.provinceCode
                            model.user.district = it.adName
                            model.user.districtId = it.adCode
                            model.addressDetail = it.snippet
                            model.user.latitude = it.latLonPoint.latitude.toString()
                            model.user.longitude = it.latLonPoint.longitude.toString()
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val CODE_AVATAR = 1
        const val CODE_BUSINESS_CARD = 2
        const val CODE_CERTIFICATION = 3
        const val CODE_ENTERPRISE_TYPE = 4
        const val CODE_ENTERPRISE = 5
        const val CODE_PROJECT = 6
        fun start(activity: BaseActivity) {
            activity.lookUserInfo {
                val intent =
                    IntentUserPerfectActivityBuilder(activity).setUser(it).build()
                activity.startActivity(intent)
            }
        }

        fun start(activity: BaseActivity, role: String, needLogout: Boolean = false) {
            val intent = IntentUserPerfectActivityBuilder(activity)
                .setUser(UserInfo(uid = user?.uid, userRole = role))
                .setNeedLogout(needLogout).build()
            activity.startActivity(intent)
        }
    }
}