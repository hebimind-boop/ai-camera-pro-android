package com.aicamerapro.app.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.view.MotionEvent
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.aicamerapro.app.data.AspectRatioOption
import com.aicamerapro.app.data.CameraMode
import com.aicamerapro.app.data.FlashOption
import com.aicamerapro.app.ui.theme.AmberGold
import com.aicamerapro.app.ui.theme.MutedGray
import com.aicamerapro.app.ui.theme.OledBlack
import com.aicamerapro.app.ui.theme.OledBorder
import com.aicamerapro.app.ui.theme.OledCard
import com.aicamerapro.app.ui.theme.PureWhite
import com.aicamerapro.app.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@Composable
fun CameraScreen(
    lastThumbnail: Bitmap?,
    selectedTemplate: String,
    onPhotoCaptured: (Bitmap) -> Unit,
    onOpenGallerySheet: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var flashOption by remember { mutableStateOf(FlashOption.AUTO) }
    var hdrEnabled by remember { mutableStateOf(true) }
    var aspectRatio by remember { mutableStateOf(AspectRatioOption.RATIO_4_3) }
    var activeMode by remember { mutableStateOf(CameraMode.PHOTO) }
    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_BACK) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var showModeMenu by remember { mutableStateOf(false) }
    var showShutterFlash by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }

    var focusRingPos by remember { mutableStateOf<Offset?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(focusRingPos) {
        if (focusRingPos != null) {
            delay(1100)
            focusRingPos = null
        }
    }

    LaunchedEffect(lensFacing) {
        bindCamera(
            context = context,
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            lensFacing = lensFacing,
            flashOption = flashOption,
            onBound = { cam, capture ->
                boundCamera = cam
                imageCapture = capture
                zoomRatio = 1f
                cam.cameraControl.setZoomRatio(1f)
            },
            onError = onShowError
        )
    }

    LaunchedEffect(flashOption, boundCamera, imageCapture) {
        imageCapture?.flashMode = when (flashOption) {
            FlashOption.AUTO -> ImageCapture.FLASH_MODE_AUTO
            FlashOption.ON -> ImageCapture.FLASH_MODE_ON
            FlashOption.OFF -> ImageCapture.FLASH_MODE_OFF
        }
        val cam = boundCamera
        if (cam != null && cam.cameraInfo.hasFlashUnit()) {
            cam.cameraControl.enableTorch(false)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // 1. TOP CONTROL BAR (5 evenly spaced icons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { flashOption = flashOption.next() }) {
                val icon = when (flashOption) {
                    FlashOption.AUTO -> Icons.Default.FlashAuto
                    FlashOption.ON -> Icons.Default.FlashOn
                    FlashOption.OFF -> Icons.Default.FlashOff
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "Flash ${flashOption.label}",
                    tint = if (flashOption == FlashOption.ON) AmberGold else PureWhite
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { hdrEnabled = !hdrEnabled }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "HDR",
                    color = if (hdrEnabled) AmberGold else PureWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { aspectRatio = aspectRatio.next() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = aspectRatio.label,
                    color = PureWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = onOpenTemplates) {
                Icon(
                    imageVector = Icons.Default.FilterVintage,
                    contentDescription = "Optional Templates",
                    tint = if (selectedTemplate != "Auto DSLR") AmberGold else PureWhite
                )
            }

            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = PureWhite
                )
            }
        }

        // 2. LIVE VIEWFINDER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(OledBlack),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { mod ->
                        if (aspectRatio == AspectRatioOption.RATIO_16_9) {
                            mod.fillMaxSize()
                        } else {
                            mod.aspectRatio(aspectRatio.ratio)
                        }
                    }
                    .clip(RoundedCornerShape(4.dp))
                    .pointerInput(boundCamera) {
                        detectTransformGestures { _, _, zoom, _ ->
                            val cam = boundCamera ?: return@detectTransformGestures
                            val zoomState = cam.cameraInfo.zoomState.value ?: return@detectTransformGestures
                            val nextZoom = (zoomState.zoomRatio * zoom)
                                .coerceIn(zoomState.minZoomRatio, zoomState.maxZoomRatio.coerceAtMost(8f))
                            zoomRatio = nextZoom
                            cam.cameraControl.setZoomRatio(nextZoom)
                        }
                    }
            ) {
                AndroidView(
                    factory = {
                        previewView.setOnTouchListener { view, event ->
                            if (event.action == MotionEvent.ACTION_UP) {
                                val factory = previewView.meteringPointFactory
                                val point = factory.createPoint(event.x, event.y)
                                val action = FocusMeteringAction.Builder(point)
                                    .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                    .build()
                                boundCamera?.cameraControl?.startFocusAndMetering(action)
                                focusRingPos = Offset(event.x, event.y)
                                view.performClick()
                            }
                            true
                        }
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Floating HDR gold pill badge at top-center
                androidx.compose.animation.AnimatedVisibility(
                    visible = hdrEnabled,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AmberGold)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "HDR",
                            color = OledBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Active non-default template chip hint
                if (selectedTemplate != "Auto DSLR") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(OledBlack.copy(alpha = 0.7f))
                            .border(1.dp, AmberGold, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = selectedTemplate,
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Tap-to-focus gold ring
                focusRingPos?.let { pos ->
                    val ringPx = with(density) { 64.dp.toPx() }
                    Canvas(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (pos.x - ringPx / 2f).roundToInt(),
                                    (pos.y - ringPx / 2f).roundToInt()
                                )
                            }
                            .size(64.dp)
                    ) {
                        drawCircle(
                            color = AmberGold,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                // Bottom-center zoom pill (1X / 2X)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(OledBlack.copy(alpha = 0.65f))
                        .border(1.dp, PureWhite.copy(alpha = 0.25f), RoundedCornerShape(50))
                        .clickable {
                            val target = if (zoomRatio < 1.5f) 2f else 1f
                            val cam = boundCamera
                            val maxZ = cam?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 2f
                            val clamped = target.coerceAtMost(maxZ)
                            zoomRatio = clamped
                            cam?.cameraControl?.setZoomRatio(clamped)
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    val label = if (zoomRatio >= 1.95f && zoomRatio <= 2.05f) {
                        "2X"
                    } else if (zoomRatio <= 1.05f) {
                        "1X"
                    } else {
                        String.format("%.1fX", zoomRatio)
                    }
                    Text(
                        text = label,
                        color = if (zoomRatio > 1.05f) AmberGold else PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Shutter flash effect
                if (showShutterFlash) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PureWhite.copy(alpha = 0.7f))
                    )
                }
            }

            // Floating Mode Menu (bottom-left)
            androidx.compose.animation.AnimatedVisibility(
                visible = showModeMenu,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(164.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(OledCard)
                        .border(1.dp, OledBorder, RoundedCornerShape(16.dp))
                        .padding(8.dp)
                ) {
                    listOf(
                        CameraMode.AUTO_DSLR,
                        CameraMode.EXPERT,
                        CameraMode.NIGHT,
                        CameraMode.PORTRAIT
                    ).forEach { mode ->
                        val isActive = activeMode == mode
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isActive) AmberGold else Color.Transparent)
                                .clickable {
                                    activeMode = mode
                                    showModeMenu = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = mode.label,
                                color = if (isActive) OledBlack else PureWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 3. MODE SELECTOR BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { showModeMenu = !showModeMenu }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "More Modes",
                    tint = if (showModeMenu) AmberGold else PureWhite
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModePill(
                    label = "GALLERY",
                    active = false,
                    onClick = onOpenGallerySheet
                )
                ModePill(
                    label = if (activeMode in listOf(CameraMode.AUTO_DSLR, CameraMode.EXPERT, CameraMode.NIGHT)) {
                        activeMode.label
                    } else {
                        "PHOTO"
                    },
                    active = activeMode != CameraMode.PORTRAIT,
                    onClick = { activeMode = CameraMode.PHOTO }
                )
                ModePill(
                    label = "PORTRAIT",
                    active = activeMode == CameraMode.PORTRAIT,
                    onClick = { activeMode = CameraMode.PORTRAIT }
                )
            }

            IconButton(onClick = onOpenTemplates) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI Enhance Styles",
                    tint = AmberGold
                )
            }
        }

        // 4. BOTTOM SHUTTER DOCK
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .padding(horizontal = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Gallery thumbnail
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(OledCard)
                    .border(1.5.dp, PureWhite.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenGallerySheet),
                contentAlignment = Alignment.Center
            ) {
                if (lastThumbnail != null) {
                    Image(
                        bitmap = lastThumbnail.asImageBitmap(),
                        contentDescription = "Open Gallery",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Open Gallery",
                        tint = PureWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Center: Large white hollow ring shutter button
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (isPressed || isCapturing) 0.88f else 1f,
                label = "shutterScale"
            )

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .border(4.dp, PureWhite, CircleShape)
                    .background(OledBlack)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = !isCapturing
                    ) {
                        val capture = imageCapture ?: return@clickable
                        isCapturing = true
                        showShutterFlash = true
                        scope.launch {
                            delay(120)
                            showShutterFlash = false
                        }

                        val tempFile = File(context.cacheDir, "capture_${System.currentTimeMillis()}.jpg")
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
                        capture.takePicture(
                            outputOptions,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                    scope.launch {
                                        val bmp = withContext(Dispatchers.IO) {
                                            val decoded = ImageUtils.decodeFileWithExif(tempFile)
                                            tempFile.delete()
                                            decoded?.let { ImageUtils.cropToAspectRatio(it, aspectRatio) }
                                        }
                                        isCapturing = false
                                        if (bmp != null) {
                                            onPhotoCaptured(bmp)
                                        } else {
                                            onShowError("Failed to decode captured photo.")
                                        }
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                    tempFile.delete()
                                    onShowError("Capture error: ${exception.message}")
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(OledBlack)
                        .border(1.dp, PureWhite.copy(alpha = 0.25f), CircleShape)
                )
            }

            // Right: Circular camera flip button
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(OledCard)
                    .border(1.dp, OledBorder, CircleShape)
                    .clickable {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Cameraswitch,
                    contentDescription = "Flip Camera",
                    tint = PureWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (active) AmberGold else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) OledBlack else MutedGray,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp
        )
    }
}

private fun bindCamera(
    context: Context,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    previewView: PreviewView,
    lensFacing: Int,
    flashOption: FlashOption,
    onBound: (Camera, ImageCapture) -> Unit,
    onError: (String) -> Unit
) {
    val providerFuture = ProcessCameraProvider.getInstance(context)
    providerFuture.addListener({
        try {
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .setFlashMode(
                    when (flashOption) {
                        FlashOption.AUTO -> ImageCapture.FLASH_MODE_AUTO
                        FlashOption.ON -> ImageCapture.FLASH_MODE_ON
                        FlashOption.OFF -> ImageCapture.FLASH_MODE_OFF
                    }
                )
                .build()

            val selector = CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build()

            provider.unbindAll()
            val camera = provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
            onBound(camera, capture)
        } catch (e: Exception) {
            onError("Camera init failed: ${e.message}")
        }
    }, ContextCompat.getMainExecutor(context))
}
