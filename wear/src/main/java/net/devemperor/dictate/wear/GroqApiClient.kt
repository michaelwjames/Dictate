package net.devemperor.dictate.wear

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object GroqApiClient {
    private const val BASE_URL = "https://api.groq.com/openai/"

    val client: GroqApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GroqApi::class.java)
    }
}
