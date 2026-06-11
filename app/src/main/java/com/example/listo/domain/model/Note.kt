package com.example.listo.domain.model

data class Note(
    val id: Long = 0L,
    val title: String,
    val content: String,
    val color: Int,
    val tags: List<String>,
    val imagePath: String? = null,
    val timestamp: Long,
    val embedding: ByteArray
)