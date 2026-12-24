package com.gilbert.gsiphonecamera

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var previewView: PreviewView
    private lateinit var capture: ImageCapture
    private lateinit var camera: Camera
    private lateinit var videoCapture: VideoCapture<Recorder>
    private var recording: Recording? = null
    private var isVideo = false
    private var flashOn = false
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val permissions = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        previewView = findViewById(R.id.preview)
        findViewById<Button>(R.id.capture).setOnClickListener { if (isVideo) stopVideo() else takePhoto() }
        findViewById<Button>(R.id.video).setOnClickListener {
            isVideo = !isVideo
            findViewById<Button>(R.id.video).text = if (isVideo) "PHOTO" else "VIDEO"
            findViewById<TextView>(R.id.status).text = if (isVideo) "VIDEO • READY" else "PHOTO • READY"
        }
        findViewById<Button>(R.id.flash).setOnClickListener {
            flashOn = !flashOn
            camera.cameraControl.enableTorch(flashOn)
            findViewById<Button>(R.id.flash).text = if (flashOn) "FLASH ON" else "FLASH OFF"
        }
        findViewById<Button>(R.id.zoomOne).setOnClickListener { setZoom(1f) }
        findViewById<Button>(R.id.zoomWide).setOnClickListener {
            val min = camera.cameraInfo.zoomState.value?.minZoomRatio ?: 1f
            // Digital zoom-out is not available below 1x; keep the UI honest.
            if (min < 1f) setZoom(0.5f) else {
                setZoom(1f)
                Toast.makeText(this, "Lensa 0.5x fisik tidak terdeteksi; memakai 1x.", Toast.LENGTH_LONG).show()
            }
        }
        findViewById<Button>(R.id.live).setOnClickListener {
            Toast.makeText(this, "Live Photo (foto + klip pendek) masuk pembaruan berikutnya.", Toast.LENGTH_LONG).show()
        }
        if (permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) startCamera()
        else ActivityCompat.requestPermissions(this, permissions, 10)
    }

    private fun setZoom(ratio: Float) {
        val state = camera.cameraInfo.zoomState.value ?: return
        camera.cameraControl.setZoomRatio(ratio.coerceIn(state.minZoomRatio, state.maxZoomRatio))
        findViewById<TextView>(R.id.status).text = "PHOTO • ${ratio}x"
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build()
            val recorder = Recorder.Builder().setQualitySelector(QualitySelector.from(Quality.FHD)).build()
            videoCapture = VideoCapture.withOutput(recorder)
            try {
                provider.unbindAll()
                camera = provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture, videoCapture)
            } catch (e: Exception) {
                Toast.makeText(this, "Kamera gagal dibuka: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val name = "GS_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())}"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "$name.jpg")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GS_iPhone_Camera")
        }
        val options = ImageCapture.OutputFileOptions.Builder(
            contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
        ).build()
        capture.takePicture(options, ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                Toast.makeText(this@MainActivity, "Foto tersimpan. Profil warna lanjutan menyusul.", Toast.LENGTH_SHORT).show()
            }
            override fun onError(exc: ImageCaptureException) {
                Toast.makeText(this@MainActivity, "Gagal foto: ${exc.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun startVideo() {
        val name = "GS_VIDEO_${System.currentTimeMillis()}"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "$name.mp4")
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/GS_iPhone_Camera")
        }
        val output = MediaStoreOutputOptions.Builder(contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            .setContentValues(values).build()
        val pending = videoCapture.output.prepareRecording(this, output)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            pending.withAudioEnabled()
        }
        recording = pending.start(ContextCompat.getMainExecutor(this)) { event ->
            if (event is VideoRecordEvent.Finalize) {
                Toast.makeText(this, if (event.hasError()) "Video gagal disimpan" else "Video tersimpan", Toast.LENGTH_SHORT).show()
                recording = null
            }
        }
    }

    private fun stopVideo() {
        recording?.stop()
        recording = null
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10 && grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) startCamera()
        else Toast.makeText(this, "Izin kamera dan mikrofon diperlukan.", Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        recording?.stop()
        executor.shutdown()
        super.onDestroy()
    }
}
