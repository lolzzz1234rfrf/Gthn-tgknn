package com.bololo.icampro

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import androidx.camera.view.PreviewView
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var previewView: PreviewView
    private var imageCapture: ImageCapture? = null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var recording: Recording? = null
    private var selector = CameraSelector.DEFAULT_BACK_CAMERA
    private var mode = "FOTO"
    private var filter = "Original"

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.CAMERA] == true) startCamera()
        else Toast.makeText(this, "Permissão da câmera necessária.", Toast.LENGTH_LONG).show()
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            // Abre o visualizador padrão do Android para a imagem/vídeo escolhido.
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(it, contentResolver.getType(it) ?: "*/*")
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try { startActivity(intent) } catch (_: Exception) {
                Toast.makeText(this, "Não foi possível abrir este arquivo.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        previewView = findViewById(R.id.preview)

        findViewById<Button>(R.id.galleryButton).setOnClickListener { galleryLauncher.launch("*/*") }
        findViewById<Button>(R.id.switchButton).setOnClickListener {
            selector = if (selector == CameraSelector.DEFAULT_BACK_CAMERA) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
            startCamera()
        }
        findViewById<ImageButton>(R.id.shutterButton).setOnClickListener {
            if (mode == "FOTO") takePhoto() else toggleVideo()
        }
        findViewById<Button>(R.id.photoMode).setOnClickListener { setMode("FOTO") }
        findViewById<Button>(R.id.videoMode).setOnClickListener { setMode("VÍDEO") }
        findViewById<Button>(R.id.slowMode).setOnClickListener {
            Toast.makeText(this, "Câmera lenta depende do suporte de alta taxa de quadros do aparelho; será habilitada em uma próxima versão.", Toast.LENGTH_LONG).show()
            setMode("LENTA")
        }
        findViewById<Button>(R.id.timeMode).setOnClickListener {
            Toast.makeText(this, "Time-lapse será implementado na próxima versão.", Toast.LENGTH_LONG).show()
            setMode("TIME-LAPSE")
        }

        listOf(
            R.id.filterOriginal to "Original", R.id.filterVivid to "Vivo",
            R.id.filterWarm to "Quente", R.id.filterCool to "Frio", R.id.filterDrama to "Dramático"
        ).forEach { (id, name) ->
            findViewById<Button>(id).setOnClickListener {
                filter = name
                findViewById<TextView>(R.id.filterLabel).text = "FILTRO: ${name.uppercase(Locale.getDefault())}"
                Toast.makeText(this, "Filtro selecionado: $name (aplicação na foto será adicionada na próxima versão).", Toast.LENGTH_SHORT).show()
            }
        }

        if (hasPermissions()) startCamera()
        else permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
    }

    private fun hasPermissions() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    private fun setMode(newMode: String) {
        if (recording != null && newMode != "VÍDEO") stopRecording()
        mode = newMode
        findViewById<TextView>(R.id.modeLabel).text = newMode
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            imageCapture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
            val recorder = Recorder.Builder()
                .setQualitySelector(QualitySelector.from(Quality.FHD, FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)))
                .build()
            videoCapture = VideoCapture.withOutput(recorder)
            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, selector, preview, imageCapture, videoCapture)
            } catch (e: Exception) {
                Toast.makeText(this, "Não foi possível iniciar a câmera: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val capture = imageCapture ?: return
        val name = "iCamera_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/iCameraPro")
        }
        val output = ImageCapture.OutputFileOptions.Builder(
            contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
        ).build()
        capture.takePicture(output, ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                Toast.makeText(this@MainActivity, "Foto salva em Galeria > iCameraPro", Toast.LENGTH_SHORT).show()
            }
            override fun onError(exception: ImageCaptureException) {
                Toast.makeText(this@MainActivity, "Erro ao fotografar: ${exception.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun toggleVideo() {
        if (recording != null) { stopRecording(); return }
        val capture = videoCapture ?: return
        val name = "iCamera_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())}.mp4"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/iCameraPro")
        }
        val output = MediaStoreOutputOptions.Builder(contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            .setContentValues(values).build()
        var pending = capture.output.prepareRecording(this, output)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            pending = pending.withAudioEnabled()
        }
        recording = pending.start(ContextCompat.getMainExecutor(this)) { event ->
            when (event) {
                is VideoRecordEvent.Start -> Toast.makeText(this, "Gravando… toque novamente para parar.", Toast.LENGTH_SHORT).show()
                is VideoRecordEvent.Finalize -> {
                    recording = null
                    if (event.hasError()) Toast.makeText(this, "Falha ao salvar vídeo.", Toast.LENGTH_LONG).show()
                    else Toast.makeText(this, "Vídeo salvo na galeria.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun stopRecording() { recording?.stop(); recording = null }

    override fun onDestroy() {
        stopRecording()
        super.onDestroy()
    }
}
