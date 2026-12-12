package com.wormai.studio

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class PromptRequest(val prompt: String)
data class PromptResponse(val text: String)

interface BackendService {
    @POST("api/chat")
    suspend fun chat(@Body request: PromptRequest): PromptResponse
}
object GeminiApi {Ab8RN6KBXHAKeFZRYUvA4tXG0O5pTKnAnjTLS5G3Rzq7PS5oTA}
    private val service: BackendService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BACKEND_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BackendService::class.java)
    }
    suspend fun ask(prompt: String): String = service.chat(PromptRequest(prompt)).text
}
