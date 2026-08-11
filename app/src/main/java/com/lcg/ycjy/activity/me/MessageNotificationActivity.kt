package com.lcg.ycjy.activity.me

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.provider.Settings.EXTRA_APP_PACKAGE
import android.provider.Settings.EXTRA_CHANNEL_ID
import androidx.core.app.NotificationManagerCompat
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.R
import com.lcg.ycjy.databinding.ActivityMessageNotificationBinding


/**
 * 消息通知页面
 */
class MessageNotificationActivity : BaseActivity() {
    private var binding: ActivityMessageNotificationBinding? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = setContentViewBinding(R.layout.activity_message_notification)
        binding!!.model = BaseObservableMe(this).also { it.titleText = "消息通知" }
        binding!!.rlNotification.setOnClickListener {
            val intent = Intent()
            try {
                intent.action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                //这种方案适用于 API 26, 即8.0（含8.0）以上可以用
                intent.putExtra(EXTRA_APP_PACKAGE, packageName)
                intent.putExtra(EXTRA_CHANNEL_ID, applicationInfo.uid)
                //这种方案适用于 API21——25，即 5.0——7.1 之间的版本可以使用
                intent.putExtra("app_package", packageName)
                intent.putExtra("app_uid", applicationInfo.uid)
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
                // 出现异常则跳转到应用设置界面：锤子坚果3——OC105 API25
                //下面这种方案是直接跳转到当前应用的设置界面。
                intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                val uri = Uri.fromParts("package", packageName, null)
                intent.data = uri
                startActivity(intent)
            }
        }
    }

    private val manager by lazy { NotificationManagerCompat.from(this) }
    override fun onResume() {
        super.onResume()
        val enabled = manager.areNotificationsEnabled()
        binding?.rlNotification?.isClickable = !enabled
        binding?.tvNotification?.text = if (enabled) {
            ""
        } else {
            "去设置"
        }
    }

    companion object {
        fun start(activity: BaseActivity) {
            activity.startActivity(MessageNotificationActivity::class.java)
        }
    }
}