package com.aicamerapro.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class ApiException(val statusCode: Int, message: String) : Exception(message)

object ApiClient {
    const val BASE_URL = "https://ai-camera-pro.hebimind.workers.dev"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun enhancePhoto(
        imageBase64: String,
        mimeType: String = "image/jpeg",
        template: String? = null
    ): Result<EnhanceResult> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("imageBase64", imageBase64)
                put("mimeType", mimeType)
                if (!template.isNullOrBlank()) {
                    put("template", template)
                }
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/enhance")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .header("Accept", "application/json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                val json = try {
                    if (rawBody.isNotBlank()) JSONObject(rawBody) else null
                } catch (_: Exception) {
                    null
                }

                if (!response.isSuccessful) {
                    val serverMsg = json?.optString("error")
                        ?.takeIf { it.isNotBlank() }
                        ?: rawBody.takeIf { it.isNotBlank() }
                        ?: "HTTP ${response.code} error"
                    return@withContext Result.failure(
                        ApiException(response.code, "HTTP ${response.code}: $serverMsg")
                    )
                }

                val enhancedBase64 = json?.optString("enhancedImageBase64").orEmpty()
                if (enhancedBase64.isBlank()) {
                    return@withContext Result.failure(
                        ApiException(502, "Server returned an empty image payload.")
                    )
                }

                Result.success(
                    EnhanceResult(
                        enhancedImageBase64 = enhancedBase64,
                        mimeType = json?.optString("mimeType", "image/png") ?: "image/png",
                        processingMs = json?.optLong("processingMs", 0L) ?: 0L
                    )
                )
            }
        } catch (e: IOException) {
            Result.failure(ApiException(0, "Network error: ${e.message ?: "Unable to reach server"}"))
        } catch (e: Exception) {
            Result.failure(ApiException(0, e.message ?: "Unexpected enhancement error"))
        }
    }

    suspend fun checkAppUpdate(): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/api/app-update")
                .get()
                .cacheControl(CacheControl.FORCE_NETWORK)
                .header("Accept", "application/json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        ApiException(response.code, "Update check failed (HTTP ${response.code})")
                    )
                }
                val json = JSONObject(rawBody)
                Result.success(
                    AppUpdateInfo(
                        versionCode = json.optInt("versionCode", 1),
                        versionName = json.optString("versionName", "1.0.0"),
                        apkUrl = json.optString("apkUrl", ""),
                        releaseNotes = json.optString("releaseNotes", ""),
                        forceUpdate = json.optBoolean("forceUpdate", false)
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
