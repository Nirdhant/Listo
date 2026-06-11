package com.example.listo.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class GeminiEmbeddingRequest(
    val content: GeminiContent
)

@Serializable
data class GeminiContent(
    val parts: List<GeminiPart>
)

@Serializable
data class GeminiPart(
    val text: String
)


@Serializable
data class GeminiEmbeddingResponse(
    val embedding: GeminiEmbeddingValues
)

@Serializable
data class GeminiEmbeddingValues(
    val values: List<Float>
)
