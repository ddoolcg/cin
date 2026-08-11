package com.lcg.image

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.Size
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.isGone
import com.bumptech.glide.Glide
import com.lcg.base.getCacheFile
import com.lcg.base.startActivityForResult
import com.lcg.base.ui
import com.lcg.image.databinding.ActivityTakePhotoBinding
import com.lcg.mylibrary.BaseActivity
import com.lcg.mylibrary.PermissionsActivity
import com.lcg.mylibrary.utils.UIUtils
import com.lcg.mylibrary.utils.setContentViewBinding
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit


class TakePhotoActivity : PermissionsActivity() {
    var filePath = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val size = Size(1080, 1920)
        val preview = Preview.Builder()
            .setTargetResolution(size)
            .build()
        val imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setTargetResolution(size)
            .build()
        val cameraProvider = ProcessCameraProvider.getInstance(this).get()
        cameraProvider.unbindAll() //重新绑定之前必须先取消绑定
        val camera =
            cameraProvider.bindToLifecycle(
                this,
                CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build(),
                preview,
                imageCapture
            )
        val executor = Executors.newSingleThreadExecutor()
        //
        setContentViewBinding<ActivityTakePhotoBinding>(R.layout.activity_take_photo).let { binding ->
            preview.setSurfaceProvider(binding.pv.surfaceProvider)
            binding.finish.setOnClickListener { finish() }
            binding.cancel.setOnClickListener {
                binding.cancel.isGone = true
                binding.ok.isGone = true
                binding.take.isGone = false
                binding.iv.setImageBitmap(null)
            }
            binding.ok.setOnClickListener {
                setResult(RESULT_OK, Intent().putExtra("filePath", filePath))
                finish()
            }
            binding.take.setOnClickListener {
                it.isGone = true
                val cacheFile = getCacheFile("", "img/${SystemClock.elapsedRealtime()}.jpg")
                filePath = cacheFile.path
                val outputFileOptions = ImageCapture.OutputFileOptions.Builder(cacheFile).build()
                val factory: MeteringPointFactory = SurfaceOrientedMeteringPointFactory(1.0f, 1.0f)
                val point = factory.createPoint(0.5f, 0.5f)
                val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
                    .setAutoCancelDuration(3, TimeUnit.SECONDS).build()
                val future = camera.cameraControl.startFocusAndMetering(action)
                future.addListener({
                    imageCapture.takePicture(outputFileOptions, executor, object :
                        ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            if (!isDestroyed)
                                ui {
                                    if (!isDestroyed) {
                                        binding.cancel.isGone = false
                                        binding.ok.isGone = false
                                        Glide.with(this@TakePhotoActivity).load(filePath)
                                            .dontAnimate()
                                            .into(binding.iv)
                                    }
                                }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            UIUtils.showToastSafe("拍照失败")
                        }
                    })
                }, ContextCompat.getMainExecutor(this@TakePhotoActivity))
            }
        }
    }

    companion object {
        fun start(activity: BaseActivity) {
            if (activity is PermissionsActivity) {
                activity.requestPermissions(Manifest.permission.CAMERA) {
                    if (it)
                        activity.startActivityForResult(TakePhotoActivity::class.java)
                    else
                        UIUtils.showToastSafe("无法打开相机")
                }
            } else {
                activity.startActivityForResult(TakePhotoActivity::class.java)
            }
        }
    }
}