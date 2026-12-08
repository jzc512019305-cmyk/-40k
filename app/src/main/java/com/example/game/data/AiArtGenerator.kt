package com.example.game.data

import android.content.Context
import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Real Gemini / Imagen AI portrait generator over HTTPS.
 *
 * Key resolution order:
 * 1. User-supplied API key saved in 【立绘工坊】 (DataStore)
 * 2. BuildConfig.GEMINI_API_KEY (injected via AI Studio Secrets / .env) if non-placeholder
 *
 * Generation pipeline:
 * 1. Primary: imagen-3.0-generate-002:predict (returns PNG bytesBase64Encoded)
 * 2. Automatic fallback: gemini-2.5-flash-image:generateContent (returns inlineData base64)
 * Saves the decoded PNG directly into ArtStorageManager so every screen refreshes immediately.
 */
object AiArtGenerator {

    private const val IMAGEN_ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/imagen-3.0-generate-002:predict"
    private const val FLASH_IMAGE_ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-image:generateContent"

    fun resolveApiKey(userCustomKey: String): String {
        val trimmedUser = userCustomKey.trim()
        if (trimmedUser.isNotEmpty()) return trimmedUser
        val buildKey = runCatching { BuildConfig.GEMINI_API_KEY }.getOrDefault("").trim()
        if (buildKey.isNotEmpty() && buildKey != "MY_GEMINI_API_KEY") return buildKey
        return ""
    }

    suspend fun generateAndSave(
        context: Context,
        artKey: String,
        prompt: String,
        aspectRatio: String = "3:4",
        userCustomKey: String
    ): PortraitAiResult = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey(userCustomKey)
        if (apiKey.isBlank()) {
            return@withContext PortraitAiResult.Error(
                message = "未检测到 Gemini API Key！请在【立绘工坊】顶部输入并保存您的 Gemini API Key（或在 AI Studio Secrets 中配置 GEMINI_API_KEY）。",
                promptToCopy = prompt
            )
        }

        // 1. Primary attempt: Imagen 3.0
        val imagenResult = callImagenPredict(apiKey, prompt, aspectRatio)
        val imageBytes = if (imagenResult.first != null) {
            imagenResult.first!!
        } else {
            // 2. Fallback: gemini-2.5-flash-image
            val flashResult = callGeminiFlashImage(apiKey, prompt, aspectRatio)
            if (flashResult.first != null) {
                flashResult.first!!
            } else {
                val errMsg = flashResult.second ?: imagenResult.second ?: "未知生图错误"
                return@withContext PortraitAiResult.Error(
                    message = "AI 生图失败：$errMsg",
                    promptToCopy = prompt
                )
            }
        }

        val savedPath = ArtStorageManager.saveBytes(context, artKey, imageBytes)
        if (savedPath != null) {
            PortraitAiResult.Success(savedPath)
        } else {
            PortraitAiResult.Error(
                message = "图片生成成功，但写入本地存储失败，请检查可用存储空间。",
                promptToCopy = prompt
            )
        }
    }

    private fun callImagenPredict(
        apiKey: String,
        prompt: String,
        aspectRatio: String
    ): Pair<ByteArray?, String?> {
        var conn: HttpURLConnection? = null
        return try {
            val payload = JSONObject().apply {
                put("instances", JSONArray().put(JSONObject().put("prompt", prompt)))
                put(
                    "parameters",
                    JSONObject().apply {
                        put("sampleCount", 1)
                        put("aspectRatio", aspectRatio)
                        put("outputOptions", JSONObject().put("mimeType", "image/png"))
                    }
                )
            }
            conn = (URL(IMAGEN_ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 45_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }
            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            if (code !in 200..299) {
                return null to extractErrorMessage(body, "Imagen HTTP $code")
            }
            val root = JSONObject(body)
            val predictions = root.optJSONArray("predictions")
            if (predictions != null && predictions.length() > 0) {
                val b64 = predictions.getJSONObject(0).optString("bytesBase64Encoded", "")
                if (b64.isNotBlank()) {
                    return Base64.decode(b64, Base64.DEFAULT) to null
                }
            }
            null to "Imagen 返回空图像"
        } catch (e: Exception) {
            null to (e.message ?: "Imagen 网络异常")
        } finally {
            conn?.disconnect()
        }
    }

    private fun callGeminiFlashImage(
        apiKey: String,
        prompt: String,
        aspectRatio: String
    ): Pair<ByteArray?, String?> {
        var conn: HttpURLConnection? = null
        return try {
            val fullPrompt = "Generate a single high-resolution artwork ($aspectRatio aspect ratio). $prompt"
            val payload = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", fullPrompt))
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("responseModalities", JSONArray().put("IMAGE"))
                    }
                )
            }
            conn = (URL(FLASH_IMAGE_ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 50_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }
            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            if (code !in 200..299) {
                return null to extractErrorMessage(body, "Gemini Image HTTP $code")
            }
            val root = JSONObject(body)
            val candidates = root.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val parts = candidates.getJSONObject(0)
                    .optJSONObject("content")
                    ?.optJSONArray("parts")
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        val part = parts.getJSONObject(i)
                        val inline = part.optJSONObject("inlineData") ?: part.optJSONObject("inline_data")
                        val data = inline?.optString("data", "") ?: ""
                        if (data.isNotBlank()) {
                            return Base64.decode(data, Base64.DEFAULT) to null
                        }
                    }
                }
            }
            null to "Gemini Flash Image 未返回图片数据"
        } catch (e: Exception) {
            null to (e.message ?: "网络请求异常")
        } finally {
            conn?.disconnect()
        }
    }

    private fun readStream(stream: java.io.InputStream?): String {
        if (stream == null) return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    }

    private fun extractErrorMessage(body: String, fallback: String): String {
        return try {
            val obj = JSONObject(body)
            obj.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
