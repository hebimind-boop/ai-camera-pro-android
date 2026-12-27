package com.aicamerapro.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.aicamerapro.app.data.ApiClient
import com.aicamerapro.app.data.AppScreen
import com.aicamerapro.app.data.AppUpdateInfo
import com.aicamerapro.app.data.CameraSettings
import com.aicamerapro.app.data.SavedPhotoItem
import com.aicamerapro.app.ui.components.GalleryPickerDialog
import com.aicamerapro.app.ui.components.SettingsDialog
import com.aicamerapro.app.ui.components.TemplatePickerDialog
import com.aicamerapro.app.ui.components.UpdateDialog
import com.aicamerapro.app.ui.screens.CameraScreen
import com.aicamerapro.app.ui.screens.ReviewAndResultScreen
import com.aicamerapro.app.ui.theme.AICameraProTheme
import com.aicamerapro.app.ui.theme.AmberGold
import com.aicamerapro.app.ui.theme.MutedGray
import com.aicamerapro.app.ui.theme.OledBlack
import com.aicamerapro.app.ui.theme.OledCard
import com.aicamerapro.app.ui.theme.PureWhite
import com.aicamerapro.app.util.AppUpdater
import com.aicamerapro.app.util.ImageUtils
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK)
        )
        setContent {
            AICameraProTheme {
                AICameraProRoot()
            }
        }
    }
}

@Composable
private fun AICameraProRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Camera) }
    var selectedTemplate by remember { mutableStateOf("Auto DSLR") }
    var settings by remember { mutableStateOf(CameraSettings()) }

    var showSettings by remember { mutableStateOf(false) }
    var showTemplates by remember { mutableStateOf(false) }
    var showGallery by remember { mutableStateOf(false) }

    var isEnhancing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    var recentPhotos by remember { mutableStateOf<List<SavedPhotoItem>>(emptyList()) }
    var lastThumbnail by remember { mutableStateOf<Bitmap?>(null) }

    // Auto-updater state
    var pendingUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf<Float?>(null) }
    var updateError by remember { mutableStateOf<String?>(null) }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = "OK",
                duration = SnackbarDuration.Long
            )
        }
    }

    fun refreshGallery() {
        scope.launch {
            val items = ImageUtils.loadRecentSavedPhotos(context)
            recentPhotos = items
            if (items.isNotEmpty() && lastThumbnail == null) {
                lastThumbnail = ImageUtils.decodeUriWithExif(context, items.first().uri)
            }
        }
    }

    fun checkForUpdates(manual: Boolean) {
        scope.launch {
            isCheckingUpdate = true
            val result = ApiClient.checkAppUpdate()
            isCheckingUpdate = false
            result.onSuccess { info ->
                if (info.versionCode > BuildConfig.VERSION_CODE && info.apkUrl.isNotBlank()) {
                    pendingUpdate = info
                    updateError = null
                    downloadProgress = null
                } else if (manual) {
                    showMessage("You're on the latest version (v${BuildConfig.VERSION_NAME}).")
                }
            }.onFailure { err ->
                if (manual) {
                    showMessage(err.message ?: "Unable to check for updates.")
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = ImageUtils.decodeUriWithExif(context, uri)
                if (bmp != null) {
                    screen = AppScreen.Review(originalBitmap = bmp)
                } else {
                    showMessage("Could not open selected photo.")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
        refreshGallery()
        checkForUpdates(manual = false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
    ) {
        when (val current = screen) {
            is AppScreen.Camera -> {
                if (hasCameraPermission) {
                    CameraScreen(
                        lastThumbnail = lastThumbnail,
                        selectedTemplate = selectedTemplate,
                        onPhotoCaptured = { bmp ->
                            lastThumbnail = bmp
                            screen = AppScreen.Review(originalBitmap = bmp)
                        },
                        onOpenGallerySheet = {
                            refreshGallery()
                            showGallery = true
                        },
                        onOpenTemplates = { showTemplates = true },
                        onOpenSettings = { showSettings = true },
                        onShowError = { showMessage(it) }
                    )
                } else {
                    CameraPermissionPrompt(
                        onGrantClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                    )
                }
            }

            is AppScreen.Review -> {
                ReviewAndResultScreen(
                    originalBitmap = current.originalBitmap,
                    enhancedBitmap = current.enhancedBitmap,
                    processingMs = current.processingMs,
                    selectedTemplate = selectedTemplate,
                    isEnhancing = isEnhancing,
                    isSaving = isSaving,
                    onSelectTemplate = { selectedTemplate = it },
                    onEnhanceClick = {
                        scope.launch {
                            isEnhancing = true
                            val base64 = ImageUtils.resizeAndEncodeJpegBase64(
                                bitmap = current.originalBitmap,
                                maxDimension = settings.maxUploadDimension,
                                quality = 88
                            )
                            val templateToSend = selectedTemplate.takeIf { it != "Auto DSLR" }
                            val res = ApiClient.enhancePhoto(
                                imageBase64 = base64,
                                mimeType = "image/jpeg",
                                template = templateToSend
                            )
                            res.onSuccess { data ->
                                val outBmp = ImageUtils.decodeBase64ToBitmap(data.enhancedImageBase64)
                                isEnhancing = false
                                if (outBmp != null) {
                                    screen = current.copy(
                                        enhancedBitmap = outBmp,
                                        enhancedMimeType = data.mimeType,
                                        processingMs = data.processingMs
                                    )
                                } else {
                                    showMessage("Received invalid image bytes from backend.")
                                }
                            }.onFailure { err ->
                                isEnhancing = false
                                showMessage(err.message ?: "Enhancement failed.")
                            }
                        }
                    },
                    onSaveClick = {
                        val bmpToSave = current.enhancedBitmap ?: current.originalBitmap
                        scope.launch {
                            isSaving = true
                            val res = ImageUtils.saveBitmapToGallery(
                                context = context,
                                bitmap = bmpToSave,
                                quality = settings.jpegQuality
                            )
                            isSaving = false
                            res.onSuccess {
                                lastThumbnail = bmpToSave
                                refreshGallery()
                                showMessage("Saved HD photo to Pictures/AICameraPro")
                            }.onFailure { err ->
                                showMessage("Save failed: ${err.message}")
                            }
                        }
                    },
                    onTryTemplateClick = {
                        screen = current.copy(enhancedBitmap = null, processingMs = null)
                    },
                    onShareClick = {
                        val bmpToShare = current.enhancedBitmap ?: current.originalBitmap
                        scope.launch {
                            try {
                                ImageUtils.shareBitmap(context, bmpToShare)
                            } catch (e: Exception) {
                                showMessage("Share failed: ${e.message}")
                            }
                        }
                    },
                    onRetakeClick = {
                        screen = AppScreen.Camera
                    }
                )
            }
        }

        // Modals
        if (showSettings) {
            SettingsDialog(
                settings = settings,
                onSettingsChange = { settings = it },
                onCheckForUpdates = { checkForUpdates(manual = true) },
                isCheckingUpdate = isCheckingUpdate,
                onDismiss = { showSettings = false }
            )
        }

        if (showTemplates) {
            TemplatePickerDialog(
                selectedTemplate = selectedTemplate,
                onSelect = { selectedTemplate = it },
                onDismiss = { showTemplates = false }
            )
        }

        if (showGallery) {
            GalleryPickerDialog(
                recentPhotos = recentPhotos,
                onPickSavedPhoto = { item ->
                    scope.launch {
                        val bmp = ImageUtils.decodeUriWithExif(context, item.uri)
                        if (bmp != null) {
                            screen = AppScreen.Review(originalBitmap = bmp)
                        } else {
                            showMessage("Could not load photo.")
                        }
                    }
                },
                onOpenSystemPicker = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onDismiss = { showGallery = false }
            )
        }

        pendingUpdate?.let { info ->
            UpdateDialog(
                updateInfo = info,
                downloadProgress = downloadProgress,
                errorMessage = updateError,
                onUpdateClick = {
                    scope.launch {
                        updateError = null
                        downloadProgress = 0.02f
                        val res = AppUpdater.downloadApk(context, info.apkUrl) { progress ->
                            downloadProgress = progress
                        }
                        res.onSuccess { apkFile ->
                            downloadProgress = null
                            AppUpdater.installApk(context, apkFile)
                        }.onFailure { err ->
                            downloadProgress = null
                            updateError = err.message ?: "Download failed."
                        }
                    }
                },
                onDismiss = { pendingUpdate = null }
            )
        }

        // High-contrast OLED Snackbar for exact API errors & confirmations
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 18.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = OledCard,
                contentColor = PureWhite,
                actionColor = AmberGold,
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
}

@Composable
private fun CameraPermissionPrompt(onGrantClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Camera Access Required",
            color = PureWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Allow camera permission to capture photos and enhance them into DSLR quality with AI.",
            color = MutedGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onGrantClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberGold,
                contentColor = OledBlack
            )
        ) {
            Text("Enable Camera", fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}
