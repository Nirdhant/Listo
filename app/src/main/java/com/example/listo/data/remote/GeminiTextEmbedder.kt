package com.example.listo.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class GeminiTextEmbedder(
    private val httpClient: HttpClient,
    private val apiKey: String
) {
    /**
     * Hits the Gemini embedding model (gemini-embedding-2-preview) to retrieve
     * a vector list representing the input text.
     */
    suspend fun embedText(text: String): List<Float> {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-embedding-2-preview:embedContent?key=$apiKey"

        val response = httpClient.post(url) {
            contentType(ContentType.Application.Json)
            setBody(
                GeminiEmbeddingRequest(
                    content = GeminiContent(parts = listOf(GeminiPart(text)))
                )
            )
        }

        // Handle error responses from the API
        if (!response.status.isSuccess()) {
            val errorBody = response.bodyAsText()
            throw Exception("Gemini Embeddings API Error: ${response.status.value} - $errorBody")
        }

        // Deserialize JSON response using Kotlinx Serialization
        val result: GeminiEmbeddingResponse = response.body()
        return result.embedding.values
    }
}
