package net.devemperor.dictate.wear

import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface GroqApi {
    @Multipart
    @POST("v1/audio/transcriptions")
    suspend fun createTranscription(
        @Header("Authorization") apiKey: String,
        @Part file: MultipartBody.Part,
        @Part("model") model: String = "whisper-large-v3"
    ): TranscriptionResponse

    @POST("v1/chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") apiKey: String,
        @Body body: ChatCompletionRequest
    ): ChatCompletionResponse
}

data class TranscriptionResponse(
    val text: String
)

data class ChatCompletionRequest(
    val messages: List<Message>,
    val model: String
)

data class Message(
    val role: String,
    val content: String
)

data class ChatCompletionResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)
