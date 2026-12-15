package com.example.compusgo.ui


import android.Manifest
import android.content.pm.PackageManager

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview as CameraPreviewUseCase
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp

import androidx.core.content.ContextCompat

import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.example.compusgo.viewmodel.AttendanceViewModel
import com.example.compusgo.RoomDB.StudentRepository
import com.example.compusgo.data.dto.MarkAttendanceRequest
import kotlinx.coroutines.launch

import java.util.concurrent.Executors

@OptIn(ExperimentalGetImage::class)
@Composable
fun QRScannerScreen(
    navController: NavHostController,
    attendanceViewModel: AttendanceViewModel,
    studentRepository: StudentRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var scannedResult by remember { mutableStateOf<String?>(null) }
    var flashlightOn by remember { mutableStateOf(false) }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasPermission = granted
        }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101010))
    ) {

        // Camera background
        if (hasPermission) {
            CameraPreview(
                flashlightOn = flashlightOn,
                onQrScanned = { result ->
                    if (scannedResult == null) {
                        scannedResult = result
                        scope.launch {
                            val student = studentRepository.checkUser()
                            if (student != null) {
                                attendanceViewModel.markAttendance(
                                    MarkAttendanceRequest(token = result, usn = student.USN)
                                )
                                navController.navigate("attendance") {
                                    popUpTo("home")
                                }
                            }
                        }
                    }
                }
            )
        }

        // Dark overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() }
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Text(
                    text = "Scan QR Code",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(modifier = Modifier.height(45.dp))

            Text(
                text = "Scan any QR code",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Place the QR code inside the frame",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.weight(1f))

            // Scanner frame
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {

                // Transparent scanning area with green corners
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 2.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(20.dp)
                        )
                )

                // Four corner indicators
                val cornerColor = Color(0xFF7CFF6B)

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(42.dp)
                        .border(
                            width = 4.dp,
                            color = cornerColor,
                            shape = RoundedCornerShape(
                                topStart = 18.dp
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(42.dp)
                        .border(
                            width = 4.dp,
                            color = cornerColor,
                            shape = RoundedCornerShape(
                                topEnd = 18.dp
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(42.dp)
                        .border(
                            width = 4.dp,
                            color = cornerColor,
                            shape = RoundedCornerShape(
                                bottomStart = 18.dp
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(42.dp)
                        .border(
                            width = 4.dp,
                            color = cornerColor,
                            shape = RoundedCornerShape(
                                bottomEnd = 18.dp
                            )
                        )
                )

                if (scannedResult != null) {
                    Surface(
                        color = Color(0xFF15803D),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "QR detected!",
                            color = Color.White,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Flashlight
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(50.dp)
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 8.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            flashlightOn = !flashlightOn
                        },
                        enabled = hasPermission
                    ) {
                        Icon(
                            imageVector = if (flashlightOn)
                                Icons.Default.FlashOn
                            else
                                Icons.Default.FlashOff,
                            contentDescription = "Flashlight",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = "Flashlight",
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            // Bottom information panel
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF202020)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    if (scannedResult == null) {
                        Text(
                            text = "Align QR code within the frame",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Your camera will automatically scan the code",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(
                            text = "QR Code Detected",
                            color = Color(0xFF7CFF6B),
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = scannedResult ?: "",
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Permission message
        if (!hasPermission) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Camera permission is required",
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        permissionLauncher.launch(
                            Manifest.permission.CAMERA
                        )
                    }
                ) {
                    Text("Grant Permission")
                }
            }
        }
    }
}


@androidx.annotation.OptIn(ExperimentalGetImage::class)
@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    flashlightOn: Boolean,
    onQrScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    // No BarcodeScannerOptions.Builder()
    val scanner = remember {
        BarcodeScanning.getClient()
    }

    var camera by remember {
        mutableStateOf<Camera?>(null)
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            scanner.close()
        }
    }

    LaunchedEffect(flashlightOn) {
        camera?.cameraControl?.enableTorch(flashlightOn)
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->

            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }

            val cameraProviderFuture =
                ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({

                val cameraProvider = cameraProviderFuture.get()

                val preview = CameraPreviewUseCase.Builder().build()

                preview.surfaceProvider = previewView.surfaceProvider

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .build()

                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->

                    val mediaImage = imageProxy.image

                    if (mediaImage != null) {

                        val image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )

                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->

                                val result = barcodes
                                    .firstOrNull {
                                        it.format == Barcode.FORMAT_QR_CODE
                                    }
                                    ?.rawValue

                                if (result != null) {
                                    onQrScanned(result)
                                }
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }

                    } else {
                        imageProxy.close()
                    }
                }

                try {
                    cameraProvider.unbindAll()

                    camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )

                    camera?.cameraControl?.enableTorch(flashlightOn)

                } catch (e: Exception) {
                    e.printStackTrace()
                }

            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}

