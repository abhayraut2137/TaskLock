package com.example.tasklock

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.tasklock.ai.BasicAIVerificationEngine
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import android.util.Log
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors
import com.google.mlkit.vision.pose.PoseLandmark

@OptIn(ExperimentalGetImage::class)
class AIVerificationActivity : ComponentActivity() {

    private val verificationEngine =
        BasicAIVerificationEngine()

    private lateinit var poseDetector: PoseDetector

    private val cameraPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                showCameraScreen()
            } else {
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val packageName =
            intent.getStringExtra("packageName")

        val taskName =
            intent.getStringExtra("taskName")

        val taskType =
            intent.getStringExtra("taskType")

        if (
            packageName == null ||
            taskName == null ||
            taskType == null
        ) {
            finish()
            return
        }

        setupPoseDetector()

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            showCameraScreen()
        } else {
            cameraPermissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    private fun setupPoseDetector() {

        val options =
            PoseDetectorOptions.Builder()
                .setDetectorMode(
                    PoseDetectorOptions.STREAM_MODE
                )
                .build()

        poseDetector =
            PoseDetection.getClient(options)
    }

    private fun showCameraScreen() {

        setContent {

            CameraPreview(
                poseDetector = poseDetector,

                onPose = { pose ->

                    handlePoseResult(pose)
                }
            )
        }
    }

    @OptIn(androidx.camera.core.ExperimentalGetImage::class)
    @Composable
    private fun CameraPreview(
        poseDetector: PoseDetector,
        onPose: (Pose) -> Unit
    ) {
        val lifecycleOwner = LocalLifecycleOwner.current

        val analysisExecutor =
            remember {
                Executors.newSingleThreadExecutor()
            }

        DisposableEffect(Unit) {
            onDispose {
                analysisExecutor.shutdown()
            }
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),

            factory = { context ->

                val previewView =
                    PreviewView(context)

                val cameraProviderFuture =
                    ProcessCameraProvider.getInstance(context)

                cameraProviderFuture.addListener({

                    val cameraProvider =
                        cameraProviderFuture.get()

                    val preview =
                        Preview.Builder()
                            .build()

                    preview.surfaceProvider =
                        previewView.surfaceProvider

                    val imageAnalysis =
                        ImageAnalysis.Builder()
                            .setBackpressureStrategy(
                                ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                            )
                            .build()

                    imageAnalysis.setAnalyzer(
                        analysisExecutor
                    ) { imageProxy ->

                        processImage(
                            imageProxy = imageProxy,
                            poseDetector = poseDetector,
                            onPose = onPose
                        )
                    }

                    try {

                        cameraProvider.unbindAll()

                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_FRONT_CAMERA,
                            preview,
                            imageAnalysis
                        )

                    } catch (e: Exception) {

                        Log.e(
                            "CameraPreview",
                            "Camera binding failed",
                            e
                        )
                    }

                }, ContextCompat.getMainExecutor(context))

                previewView
            }
        )
    }


    @androidx.annotation.OptIn(ExperimentalGetImage::class)

    private fun processImage(
        imageProxy: ImageProxy,
        poseDetector: PoseDetector,
        onPose: (Pose) -> Unit
    ) {

        val mediaImage =
            imageProxy.image

        if (mediaImage == null) {

            imageProxy.close()
            return
        }

        val image =
            InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

        poseDetector.process(image)

            .addOnSuccessListener { pose ->

                onPose(pose)
            }

            .addOnFailureListener {

                // Pose detection failed for this frame.

            }

            .addOnCompleteListener {

                imageProxy.close()
            }
    }

    private fun handlePoseResult(
        pose: Pose
    ) {

        val leftShoulder =
            pose.getPoseLandmark(
                PoseLandmark.LEFT_SHOULDER
            )

        val leftElbow =
            pose.getPoseLandmark(
                PoseLandmark.LEFT_ELBOW
            )

        val leftWrist =
            pose.getPoseLandmark(
                PoseLandmark.LEFT_WRIST
            )

        val rightShoulder =
            pose.getPoseLandmark(
                PoseLandmark.RIGHT_SHOULDER
            )

        val rightElbow =
            pose.getPoseLandmark(
                PoseLandmark.RIGHT_ELBOW
            )

        val rightWrist =
            pose.getPoseLandmark(
                PoseLandmark.RIGHT_WRIST
            )

        if (
            leftShoulder == null ||
            leftElbow == null ||
            leftWrist == null ||
            rightShoulder == null ||
            rightElbow == null ||
            rightWrist == null
        ) {
            return
        }

        // Push-up analysis will be added here.
    }

    override fun onDestroy() {

        super.onDestroy()

        if (::poseDetector.isInitialized) {
            poseDetector.close()
        }
    }
}