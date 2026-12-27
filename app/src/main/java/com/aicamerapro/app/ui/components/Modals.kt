package com.aicamerapro.app.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aicamerapro.app.BuildConfig
import com.aicamerapro.app.data.AppUpdateInfo
import com.aicamerapro.app.data.CameraSettings
import com.aicamerapro.app.data.EnhanceTemplates
import com.aicamerapro.app.data.SavedPhotoItem
import com.aicamerapro.app.ui.theme.AmberGold
import com.aicamerapro.app.ui.theme.MutedGray
import com.aicamerapro.app.ui.theme.OledBlack
import com.aicamerapro.app.ui.theme.OledBorder
import com.aicamerapro.app.ui.theme.OledCard
import com.aicamerapro.app.ui.theme.PureWhite
import com.aicamerapro.app.util.ImageUtils

@Composable
fun UpdateDialog(
    updateInfo: AppUpdateInfo,
    downloadProgress: Float?,
    errorMessage: String?,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = {
            if (!updateInfo.forceUpdate && downloadProgress == null) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !updateInfo.forceUpdate && downloadProgress == null,
            dismissOnClickOutside = !updateInfo.forceUpdate && downloadProgress == null
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(OledCard)
                .border(1.dp, OledBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "New version v${updateInfo.versionName} available",
                    color = PureWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = updateInfo.releaseNotes.ifBlank { "Performance improvements and AI DSLR updates." },
                color = MutedGray,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            if (downloadProgress != null) {
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { downloadProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = AmberGold,
                    trackColor = OledBorder
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Downloading APK... ${(downloadProgress * 100).toInt()}%",
                    color = AmberGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = errorMessage,
                    color = Color(0xFFEF4444),
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (!updateInfo.forceUpdate && downloadProgress == null) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
                    ) {
                        Text("Later")
                    }
                    Spacer(Modifier.width(10.dp))
                }
                Button(
                    onClick = onUpdateClick,
                    enabled = downloadProgress == null,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberGold,
                        contentColor = OledBlack
                    )
                ) {
                    Text(
                        text = if (downloadProgress != null) "Downloading..." else "Update Now",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
    settings: CameraSettings,
    onSettingsChange: (CameraSettings) -> Unit,
    onCheckForUpdates: () -> Unit,
    isCheckingUpdate: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(OledCard)
                .border(1.dp, OledBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Camera Settings",
                    color = PureWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = PureWhite)
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Save JPEG Quality: ${settings.jpegQuality}%",
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = settings.jpegQuality.toFloat(),
                onValueChange = { onSettingsChange(settings.copy(jpegQuality = it.toInt())) },
                valueRange = 75f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = AmberGold,
                    activeTrackColor = AmberGold,
                    inactiveTrackColor = OledBorder
                )
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Upload Max Edge: ${settings.maxUploadDimension}px",
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1280, 1600, 2048).forEach { dim ->
                    val selected = settings.maxUploadDimension == dim
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) AmberGold else OledBlack)
                            .border(1.dp, if (selected) AmberGold else OledBorder, RoundedCornerShape(10.dp))
                            .clickable { onSettingsChange(settings.copy(maxUploadDimension = dim)) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${dim}px",
                            color = if (selected) OledBlack else PureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(OledBlack)
                    .border(1.dp, OledBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "AI Backend",
                        color = AmberGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Gemini Image-to-Image DSLR Engine",
                        color = PureWhite,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "App v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})",
                        color = MutedGray,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onCheckForUpdates,
                enabled = !isCheckingUpdate,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGold,
                    contentColor = OledBlack
                )
            ) {
                Text(
                    text = if (isCheckingUpdate) "Checking..." else "Check for Updates",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TemplatePickerDialog(
    selectedTemplate: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(OledCard)
                .border(1.dp, OledBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Optional AI Style",
                    color = PureWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = PureWhite)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Auto DSLR runs by default if you leave this unchanged.",
                color = MutedGray,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(14.dp))
            EnhanceTemplates.ALL.forEach { tmpl ->
                val isSelected = tmpl == selectedTemplate
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) AmberGold else OledBlack)
                        .border(1.dp, if (isSelected) AmberGold else OledBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            onSelect(tmpl)
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tmpl,
                        color = if (isSelected) OledBlack else PureWhite,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    if (isSelected) {
                        Text(
                            text = "ACTIVE",
                            color = OledBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryPickerDialog(
    recentPhotos: List<SavedPhotoItem>,
    onPickSavedPhoto: (SavedPhotoItem) -> Unit,
    onOpenSystemPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(OledCard)
                .border(1.dp, OledBorder, RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent & Import",
                    color = PureWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = PureWhite)
                }
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    onDismiss()
                    onOpenSystemPicker()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGold,
                    contentColor = OledBlack
                )
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pick Any Photo from Phone", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(14.dp))
            if (recentPhotos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No enhanced photos saved in Pictures/AICameraPro yet.",
                        color = MutedGray,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    items(recentPhotos, key = { it.uri.toString() }) { item ->
                        var thumb by remember(item.uri) { mutableStateOf<Bitmap?>(null) }
                        LaunchedEffect(item.uri) {
                            thumb = ImageUtils.decodeUriWithExif(context, item.uri)
                        }
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OledBlack)
                                .border(1.dp, OledBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    onDismiss()
                                    onPickSavedPhoto(item)
                                }
                        ) {
                            thumb?.let { bmp ->
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = item.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
