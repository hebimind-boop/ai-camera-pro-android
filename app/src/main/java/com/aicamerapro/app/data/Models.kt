package com.aicamerapro.app.data

import android.graphics.Bitmap
import android.net.Uri

enum class FlashOption(val label: String) {
    AUTO("AUTO"),
    ON("ON"),
    OFF("OFF");

    fun next(): FlashOption = when (this) {
        AUTO -> ON
        ON -> OFF
        OFF -> AUTO
    }
}

enum class AspectRatioOption(val label: String, val ratio: Float) {
    RATIO_4_3("4:3", 3f / 4f),
    RATIO_16_9("16:9", 9f / 16f),
    RATIO_1_1("1:1", 1f);

    fun next(): AspectRatioOption = when (this) {
        RATIO_4_3 -> RATIO_16_9
        RATIO_16_9 -> RATIO_1_1
        RATIO_1_1 -> RATIO_4_3
    }
}

enum class CameraMode(val label: String) {
    GALLERY("GALLERY"),
    PHOTO("PHOTO"),
    PORTRAIT("PORTRAIT"),
    AUTO_DSLR("AUTO DSLR"),
    EXPERT("EXPERT"),
    NIGHT("NIGHT")
}

object EnhanceTemplates {
    val ALL = listOf(
        "Auto DSLR",
        "Cinematic Portrait",
        "Golden Hour",
        "Studio Crisp",
        "Night Pro",
        "Clean Natural",
        "Street Film"
    )
}

data class EnhanceResult(
    val enhancedImageBase64: String,
    val mimeType: String,
    val processingMs: Long
)

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String,
    val forceUpdate: Boolean
)

data class SavedPhotoItem(
    val uri: Uri,
    val displayName: String,
    val dateAdded: Long
)

data class CameraSettings(
    val jpegQuality: Int = 92,
    val maxUploadDimension: Int = 1600
)

sealed class AppScreen {
    data object Camera : AppScreen()
    data class Review(
        val originalBitmap: Bitmap,
        val enhancedBitmap: Bitmap? = null,
        val enhancedMimeType: String = "image/png",
        val processingMs: Long? = null
    ) : AppScreen()
}
