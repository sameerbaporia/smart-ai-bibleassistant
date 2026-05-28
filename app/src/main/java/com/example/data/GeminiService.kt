package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiCounselor {
    private const val TAG = "GeminiCounselor"
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun seekCounsel(query: String): BriefCounselResponse = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is not configured. Using local fallback.")
            return@withContext getLocalFallback(query)
        }

        try {
            val systemPrompt = "You are a warm, compassionate, pastoral counselor. Provide gentle biblical comforting counsel for the user struggle. You must format your response strictly as a single JSON object (with no markdown decorators or code blocks) using these exact keys: 'comfortText', 'verseText', 'verseReference', 'explanation'."
            val userPrompt = "The user is struggling with: \"$query\". Please provide comfort."

            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", "$systemPrompt\n\n$userPrompt")
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                })
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "Request failed with code ${response.code}. Using local fallback.")
                return@withContext getLocalFallback(query)
            }

            val responseBody = response.body?.string() ?: throw Exception("Empty response body")
            val rawJson = JSONObject(responseBody)
            val candidates = rawJson.getJSONArray("candidates")
            val parts = candidates.getJSONObject(0).getJSONObject("content").getJSONArray("parts")
            val textResult = parts.getJSONObject(0).getString("text")

            val cleanedJson = JSONObject(textResult)
            val comfortText = cleanedJson.optString("comfortText", "May you find divine peace during this time.")
            val verseText = cleanedJson.optString("verseText", "Come to me, all you who are weary and burdened, and I will give you rest.")
            val verseReference = cleanedJson.optString("verseReference", "Matthew 11:28")
            val explanation = cleanedJson.optString("explanation", "An invitation to find true rest for our souls in times of exhaustion.")

            BriefCounselResponse(
                comfortText = comfortText,
                verseReference = verseReference,
                verseText = verseText,
                explanation = explanation
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error seeking AI counsel: ${e.message}. Using local fallback.", e)
            getLocalFallback(query)
        }
    }

    private fun getLocalFallback(query: String): BriefCounselResponse {
        val lowercaseQuery = query.lowercase()
        // Determine category matching keywords
        val category = when {
            lowercaseQuery.contains("anxiety") || lowercaseQuery.contains("stress") || lowercaseQuery.contains("panic") || lowercaseQuery.contains("worry") ->
                BibleData.categories.find { it.id == "anxiety" }
            lowercaseQuery.contains("grief") || lowercaseQuery.contains("sad") || lowercaseQuery.contains("loss") || lowercaseQuery.contains("mourn") || lowercaseQuery.contains("death") ->
                BibleData.categories.find { it.id == "grief" }
            lowercaseQuery.contains("money") || lowercaseQuery.contains("finance") || lowercaseQuery.contains("job") || lowercaseQuery.contains("bill") || lowercaseQuery.contains("debt") ->
                BibleData.categories.find { it.id == "financial" }
            lowercaseQuery.contains("relationship") || lowercaseQuery.contains("marriage") || lowercaseQuery.contains("family") || lowercaseQuery.contains("conflict") || lowercaseQuery.contains("friend") ->
                BibleData.categories.find { it.id == "relationships" }
            lowercaseQuery.contains("purpose") || lowercaseQuery.contains("lost") || lowercaseQuery.contains("future") || lowercaseQuery.contains("calling") || lowercaseQuery.contains("direction") ->
                BibleData.categories.find { it.id == "purpose" }
            else -> BibleData.categories.random()
        } ?: BibleData.categories.random()

        val verse = category.verses.random()
        val comfortText = "During quiet moments, our hearts often yearn for peace. In your current battle, remember that your steps are monitored, and your concerns are deeply cared for with eternal love. Take a gentle breath, rest in this promise, and let courage govern your thoughts."

        return BriefCounselResponse(
            comfortText = comfortText,
            verseReference = verse.reference,
            verseText = verse.text,
            explanation = verse.explanation
        )
    }
}
