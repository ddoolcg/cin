package com.lcg.ycjy

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.lcg.mylibrary.utils.L
import com.lcg.mylibrary.utils.UIUtils
import com.tencent.tinker.lib.service.DefaultTinkerResultService
import com.tencent.tinker.lib.service.PatchResult
import com.tencent.tinker.lib.util.TinkerServiceInternals
import java.io.File


/**
 * 复写DefaultTinkerResultService 避免杀进程
 *
 * @author lei.chuguang Email:475825657@qq.com
 * @version 1.0
 * @since 2019/1/10 14:59
 */
class TinkerResultService : DefaultTinkerResultService() {
    override fun onPatchResult(result: PatchResult?) {
        //        super.onPatchResult(result);   把这行注释掉，屏蔽掉父类中的方法
        if (result == null) {
            L.e("TinkerResultService received null result!!!!")
            return
        }
        L.e("TinkerResultService receive result: $result")
        TinkerServiceInternals.killTinkerPatchServiceProcess(applicationContext)
        if (result.isSuccess) {
            deleteRawPatchFile(File(result.rawPatchFilePath))
            if (checkIfNeedKill(result)) {
                UIUtils.showToastSafe("已经加载了一个热更新，下一次生效！")
                val filter = IntentFilter()
                filter.addAction(Intent.ACTION_SCREEN_OFF)
                applicationContext.registerReceiver(MyReceiver(), filter)
            }
        }
    }

    class MyReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val am = context?.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            val intent1 = Intent(context, MyReceiver::class.java)
            val pendingIntent =
                PendingIntent.getBroadcast(context, 1, intent1, PendingIntent.FLAG_CANCEL_CURRENT)
            try {
                am?.setExact(AlarmManager.RTC, System.currentTimeMillis() + 1000L, pendingIntent)
            } catch (var6: Throwable) {
                am?.set(AlarmManager.RTC, System.currentTimeMillis() + 1000L, pendingIntent)
            }
            android.os.Process.killProcess(android.os.Process.myPid())
        }
    }
}
