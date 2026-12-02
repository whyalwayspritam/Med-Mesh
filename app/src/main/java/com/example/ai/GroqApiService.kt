package com.example.ai

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

private const val TAG = "GroqApiService"
private const val GROQ_CHAT_URL = "https://api.groq.com/openai/v1/chat/completions"
private const val GROQ_AUDIO_URL = "https://api.groq.com/openai/v1/audio/transcriptions"

data class GroqCallResult(
    val content: String,
    val latencyMs: Long,
    val modelUsed: String
)

class GroqApiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    fun isKeyConfigured(): Boolean {
        val key = BuildConfig.GROQ_API_KEY
        return key.isNotBlank() && key != "MY_GROQ_API_KEY"
    }

    suspend fun completeChat(
        model: String,
        systemPrompt: String,
        userPrompt: String,
        expectJson: Boolean = false
    ): Result<GroqCallResult> = withContext(Dispatchers.IO) {
        if (!isKeyConfigured()) {
            return@withContext Result.failure(IllegalStateException("GROQ_API_KEY not configured"))
        }
        val startMs = System.currentTimeMillis()
        try {
            val payload = JSONObject().apply {
                put("model", model)
                put("temperature", 0.2)
                if (expectJson) {
                    put("response_format", JSONObject().put("type", "json_object"))
                }
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", systemPrompt))
                    put(JSONObject().put("role", "user").put("content", userPrompt))
                })
            }

            val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(GROQ_CHAT_URL)
                .addHeader("Authorization", "Bearer ${BuildConfig.GROQ_API_KEY}")
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    Log.e(TAG, "Groq HTTP ${response.code}: $raw")
                    return@withContext Result.failure(RuntimeException("Groq API error ${response.code}"))
                }
                val json = JSONObject(raw)
                val text = json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
                Result.success(GroqCallResult(content = text, latencyMs = elapsed, modelUsed = model))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Groq chat call failed for $model", e)
            Result.failure(e)
        }
    }

    suspend fun transcribeAudio(audioFile: File): Result<GroqCallResult> = withContext(Dispatchers.IO) {
        if (!isKeyConfigured()) {
            return@withContext Result.failure(IllegalStateException("GROQ_API_KEY not configured"))
        }
        val startMs = System.currentTimeMillis()
        try {
            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    audioFile.name,
                    audioFile.asRequestBody("audio/wav".toMediaType())
                )
                .addFormDataPart("model", "whisper-large-v3-turbo")
                .addFormDataPart("response_format", "json")
                .build()

            val request = Request.Builder()
                .url(GROQ_AUDIO_URL)
                .addHeader("Authorization", "Bearer ${BuildConfig.GROQ_API_KEY}")
                .post(multipart)
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(RuntimeException("Groq Whisper error ${response.code}"))
                }
                val text = JSONObject(raw).optString("text", "")
                val elapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
                Result.success(GroqCallResult(content = text, latencyMs = elapsed, modelUsed = "whisper-large-v3-turbo"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Groq Whisper transcription failed", e)
            Result.failure(e)
        }
    }
}
