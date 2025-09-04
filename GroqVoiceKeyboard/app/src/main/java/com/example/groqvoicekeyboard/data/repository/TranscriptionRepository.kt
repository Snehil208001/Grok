package com.example.groqvoicekeyboard.data.repository

import com.example.groqvoicekeyboard.BuildConfig
import com.example.groqvoicekeyboard.data.remote.ApiClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class TranscriptionRepository {

    suspend fun transcribe(file: File): Result<String> {
        return try {
            // Create a request body from the file
            val requestFile = file.asRequestBody("audio/m4a".toMediaTypeOrNull())

            // Create a MultipartBody.Part from the request body
            val body = MultipartBody.Part.createFormData("file", file.name, requestFile)

            // Get the API key from BuildConfig
            val apiKey = "Bearer ${BuildConfig.GROQ_API_KEY}"

            // Make the API call
            val response = ApiClient.apiService.transcribeAudio(apiKey, body)

            // Return the successful result
            Result.success(response.text)
        } catch (e: Exception) {
            // Print the stack trace for debugging
            e.printStackTrace()
            // Return the failure result
            Result.failure(e)
        }
    }
}