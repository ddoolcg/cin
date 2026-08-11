package com.lcg.ycjy.activity.detail

import android.content.res.Configuration
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.widget.SeekBar
import androidx.constraintlayout.motion.widget.MotionLayout
import com.aliyun.player.alivcplayerexpand.view.choice.AlivcShowMoreDialog
import com.aliyun.player.alivcplayerexpand.view.control.ControlView
import com.aliyun.player.alivcplayerexpand.view.more.AliyunShowMoreValue
import com.aliyun.player.alivcplayerexpand.view.more.ShowMoreView
import com.aliyun.player.alivcplayerexpand.view.more.TrackInfoView
import com.aliyun.player.alivcplayerexpand.widget.AliyunVodPlayerView
import com.aliyun.player.aliyunplayerbase.bean.AliyunPlayAuth
import com.aliyun.player.aliyunplayerbase.net.GetAuthInformation
import com.aliyun.player.aliyunplayerbase.view.tipsview.TipsView
import com.aliyun.player.bean.InfoCode
import com.aliyun.player.nativeclass.CacheConfig
import com.aliyun.player.nativeclass.TrackInfo
import com.aliyun.player.source.VidAuth
import com.lcg.annotation.AutoField
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.BaseObservableMe
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.setContentViewBinding
import com.lcg.ycjy.BuildConfig
import com.lcg.ycjy.R
import com.lcg.ycjy.bean.Course
import com.lcg.ycjy.databinding.ActivityPlayCourseBinding
import com.lcg.ycjy.model.item.ItemClass

class PlayCourseActivity : BaseActivity(), ControlView.OnTrackInfoClickListener {
    @AutoField
    var course: Course? = null

    @AutoField
    var index: Int? = null

    @AutoField
    var progress: Long? = null
    val items = arrayListOf<ItemClass>()
    private var binding: ActivityPlayCourseBinding? = null
    private val showMoreDialog by lazy { AlivcShowMoreDialog(this) }
    override fun onCreate(savedInstanceState: Bundle?) {
        if (course == null) {
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE) //防录屏截屏
        setManualBright()
        course?.classSectionResponseList?.mapTo(items) {
            ItemClass(it, R.layout.item_class1) {
                val indexOf = items.indexOf(it)
                if (indexOf != index) progress = 0
                index = indexOf
                val playAuth = it.bean.videoPlay?.playAuth
                val id = it.bean.videoPlay?.videoMeta?.videoId
                if (id.isNullOrEmpty() || playAuth.isNullOrEmpty()) {
                    UIUtils.showToastSafe("视频暂未生成")
                } else {
                    val vidAuth = VidAuth()
                    vidAuth.vid = id
                    vidAuth.region = "cn-shanghai"
                    vidAuth.playAuth = playAuth
                    binding!!.player.setAuthInfo(vidAuth)
                    binding!!.player.seekTo((progress ?: 0).toInt())
                }
            }
        }
        binding =
            setContentViewBinding<ActivityPlayCourseBinding>(R.layout.activity_play_course).also {
                it.model = BaseObservableMe(this).apply { titleText = course?.title ?: "" }
                it.items = items
            }
        initPlayerView()
        initPlayerConfig()
        items[index ?: 0].click(null)
    }

    private fun initPlayerView() {
        binding!!.player.let { v ->
            v.keepScreenOn = true //保持屏幕敞亮
            v.setTheme(com.aliyun.player.alivcplayerexpand.theme.Theme.Blue)
            v.setAutoPlay(true)
            var unConnected = false
            v.setNetConnectedListener(object : AliyunVodPlayerView.NetConnectedListener {
                override fun onReNetConnected(isReconnect: Boolean) {}

                override fun onNetUnConnected() {
                    unConnected = true
                }
            })
            v.setOnCompletionListener {
                if (unConnected) {
                    return@setOnCompletionListener
                }
                items[((index ?: 0) + 1) % items.size].click(null)
            }
            v.setOrientationChangeListener { _, _ ->
                showMoreDialog.dismiss()
            }
            v.setOnShowMoreClickListener {
                showMore()
            }
            v.setOnScreenBrightness {
                setWindowBrightness(it)
                v.screenBrightness = it
            }
            v.setOnTrackInfoClickListener(this)
            v.setOnTimeExpiredErrorListener { refresh() }
            v.setOnTipClickListener(object : TipsView.OnTipClickListener {
                override fun onContinuePlay() {}

                override fun onStopPlay() {}

                override fun onRetryPlay(errorCode: Int) {
                    if (errorCode == com.aliyun.player.bean.ErrorCode.ERROR_LOADING_TIMEOUT.value) {
                        v.reTry()
                    } else {
                        refresh()
                    }
                }

                override fun onReplay() {}

                override fun onRefreshSts() {
                    refresh()
                }

                override fun onWait() {}

                override fun onExit() {
                    finish()
                }

            })
            v.setOnTipsViewBackClickListener {
                finish()
            }
            v.setOnInfoListener {
                if (it.code == InfoCode.CurrentPosition)
                    progress = it.extraValue
            }
            v.screenBrightness = currentBrightValue
            v.startNetWatch()
        }
    }

    private fun refresh() {
        GetAuthInformation().getVideoPlayAuthInfo(object :
            GetAuthInformation.OnGetPlayAuthInfoListener {
            override fun onGetPlayAuthError(msg: String) {
                UIUtils.showToastSafe(msg)
            }

            override fun onGetPlayAuthSuccess(dataBean: AliyunPlayAuth.PlayAuthBean?) {
                if (dataBean != null) {
                    val auth = dataBean.playAuth
                    val item = items[index ?: 0]
                    item.bean.videoPlay?.playAuth = auth
                    item.click(null)
                }
            }
        })
    }

    /**
     * 初始化播放配置
     */
    private fun initPlayerConfig() {
        binding!!.player.let { v ->
            //界面设置
            v.setEnableHardwareDecoder(true)
            if (!BuildConfig.DEBUG)
                v.disableNativeLog()
            //缓存设置
            val cacheConfig = CacheConfig()
            cacheConfig.mEnable = true
            cacheConfig.mDir = cacheDir.path + "/video"
            cacheConfig.mMaxDurationS = 3600
            cacheConfig.mMaxSizeMB = 1024
            v.setCacheConfig(cacheConfig)
        }
    }

    override fun onResume() {
        super.onResume()
        updatePlayerViewMode()
        binding?.player?.let {
            it.setAutoPlay(true)
            it.onResume()
        }
    }

    override fun onStop() {
        super.onStop()
        binding?.player?.let {
            it.setAutoPlay(false)
            it.onStop()
        }
    }

    override fun onDestroy() {
        binding?.player?.onDestroy()
        binding = null
        super.onDestroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updatePlayerViewMode()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        updatePlayerViewMode() //解决某些手机上锁屏之后会出现标题栏的问题。
    }

    private fun updatePlayerViewMode() {
        val player = binding?.player
        if (player != null) {
            val motionLayout = player.parent as MotionLayout
            val orientation = resources.configuration.orientation
            if (orientation == Configuration.ORIENTATION_PORTRAIT) {
                this.window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                player.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
                motionLayout.transitionToStart()
            } else {
                this.window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                motionLayout.transitionToEnd()
            }
        }
    }

    private fun showMore() {
        val player = binding?.player ?: return
        //
        val moreValue = AliyunShowMoreValue()
        moreValue.speed = player.currentSpeed
        moreValue.volume = player.currentVolume.toInt()
        moreValue.scaleMode = player.scaleMode
        moreValue.isLoop = player.isLoop
        val showMoreView = ShowMoreView(this, moreValue)
        showMoreDialog.setContentView(showMoreView)
        showMoreDialog.show()
        //倍速
        showMoreView.setOnSpeedCheckedChangedListener { _, checkedId -> // 点击速度切换
            when (checkedId) {
                com.aliyun.player.alivcplayerexpand.R.id.rb_speed_normal -> {
                    player.changeSpeed(com.aliyun.player.alivcplayerexpand.view.more.SpeedValue.One)
                }
                com.aliyun.player.alivcplayerexpand.R.id.rb_speed_onequartern -> {
                    player.changeSpeed(com.aliyun.player.alivcplayerexpand.view.more.SpeedValue.OneQuartern)
                }
                com.aliyun.player.alivcplayerexpand.R.id.rb_speed_onehalf -> {
                    player.changeSpeed(com.aliyun.player.alivcplayerexpand.view.more.SpeedValue.OneHalf)
                }
                com.aliyun.player.alivcplayerexpand.R.id.rb_speed_twice -> {
                    player.changeSpeed(com.aliyun.player.alivcplayerexpand.view.more.SpeedValue.Twice)
                }
            }
        }
        // 亮度
        showMoreView.setBrightness(player.screenBrightness)
        showMoreView.setOnLightSeekChangeListener(object : ShowMoreView.OnLightSeekChangeListener {
            override fun onStart(seekBar: SeekBar) {}
            override fun onProgress(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                setWindowBrightness(progress)
                binding?.player?.screenBrightness = progress
            }

            override fun onStop(seekBar: SeekBar) {}
        })
        //初始化音量
        showMoreView.setVoiceVolume(player.currentVolume)
        showMoreView.setOnVoiceSeekChangeListener(object : ShowMoreView.OnVoiceSeekChangeListener {
            override fun onStart(seekBar: SeekBar) {}
            override fun onProgress(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                player.currentVolume = progress / 100.00f
            }

            override fun onStop(seekBar: SeekBar) {}
        })
    }

    override fun onSubtitleClick(trackInfoList: MutableList<TrackInfo>?) {}

    /**
     * 音轨改变事件
     */
    override fun onAudioClick(audioTrackInfoList: List<TrackInfo>) {
        val mTrackInfoView = TrackInfoView(this)
        mTrackInfoView.setTrackInfoLists(audioTrackInfoList)
        mTrackInfoView.setCurrentTrackInfo(binding?.player?.currentTrack(TrackInfo.Type.TYPE_AUDIO))
        showMoreDialog.setContentView(mTrackInfoView)
        showMoreDialog.show()
        mTrackInfoView.setOnAudioChangedListener { binding?.player?.selectTrack(it) }
    }

    /**
     * 码率改变事件
     */
    override fun onBitrateClick(bitrateTrackInfoList: List<TrackInfo>) {
        val mTrackInfoView = TrackInfoView(this)
        mTrackInfoView.setTrackInfoLists(bitrateTrackInfoList)
        mTrackInfoView.setCurrentTrackInfo(binding?.player?.currentTrack(TrackInfo.Type.TYPE_VIDEO))
        showMoreDialog.setContentView(mTrackInfoView)
        showMoreDialog.show()
        mTrackInfoView.setOnBitrateChangedListener { selectTrackInfo, checkedId ->
            if (checkedId == com.aliyun.player.alivcplayerexpand.R.id.auto_bitrate) {
                binding?.player?.selectAutoBitrateTrack()
            } else {
                binding?.player?.selectTrack(selectTrackInfo)
            }
        }
    }

    /**
     * 清晰度改变事件
     */
    override fun onDefinitionClick(definitionTrackInfoList: List<TrackInfo>) {
        val mTrackInfoView = TrackInfoView(this)
        mTrackInfoView.setTrackInfoLists(definitionTrackInfoList)
        mTrackInfoView.setCurrentTrackInfo(binding?.player?.currentTrack(TrackInfo.Type.TYPE_VOD))
        showMoreDialog.setContentView(mTrackInfoView)
        showMoreDialog.show()
        mTrackInfoView.setOnDefinitionChangedListener { binding?.player?.selectTrack(it) }
    }

    /**
     * 设置屏幕亮度
     */
    private fun setWindowBrightness(brightness: Int) {
        val lp = window.attributes
        lp.screenBrightness = brightness / 100.00f
        window.attributes = lp
    }

    /**
     * 仅当系统的亮度模式是非自动模式的情况下，获取当前屏幕亮度值[0, 255].
     * 如果是自动模式，那么该方法获得的值不正确。
     */
    private val currentBrightValue: Int
        get() {
            var nowBrightnessValue = 0
            try {
                nowBrightnessValue = Settings.System.getInt(
                    contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS, 255
                )
            } catch (e: Exception) {
            }
            return nowBrightnessValue
        }

    private fun setManualBright() {
        try {
            Settings.System.putInt(
                contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
        } catch (e: Exception) {
        }
    }

    companion object {
        fun start(activity: BaseActivity, course: Course, index: Int) {
            val intent =
                IntentPlayCourseActivityBuilder(activity).setCourse(course).setIndex(index).build()
            activity.startActivity(intent)
        }

        init {
            System.loadLibrary("RtsSDK")
        }
    }
}