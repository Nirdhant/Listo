package com.example.listo.domain

import kotlin.math.sqrt

/**
 * Computes the cosine similarity between two float vectors.
 * Returns a score between -1.0 and 1.0 (where 1.0 means identical direction).
 */
fun List<Float>.cosineSimilarity(other: List<Float>): Float {
    if (this.size != other.size) return 0f
    var dotProduct = 0f
    var normA = 0f
    var normB = 0f
    for (i in this.indices) {
        dotProduct += this[i] * other[i]
        normA += this[i] * this[i]
        normB += other[i] * other[i]
    }
    return if (normA == 0f || normB == 0f) 0f else dotProduct /
            (sqrt(normA.toDouble()) * sqrt(normB.toDouble())).toFloat()
}
