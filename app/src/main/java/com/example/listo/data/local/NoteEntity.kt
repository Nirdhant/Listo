package com.example.listo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "smart_notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val color: Int,
    val tags: List<String>,
    val imagePath: String?,
    val timestamp: Long,
    val embedding: ByteArray
) {
    // Manually override equals() because Kotlin data classes do not compare
    // the content of ByteArrays by default (they compare references).
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as NoteEntity

        if (id != other.id) return false
        if (title != other.title) return false
        if (content != other.content) return false
        if (color != other.color) return false
        if (tags != other.tags) return false
        if (imagePath != other.imagePath) return false
        if (timestamp != other.timestamp) return false
        if (!embedding.contentEquals(other.embedding)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + content.hashCode()
        result = 31 * result + color
        result = 31 * result + tags.hashCode()
        result = 31 * result + (imagePath?.hashCode() ?: 0)
        result = 31 * result + timestamp.hashCode()
        result = 31 * result + embedding.contentHashCode()
        return result
    }
}
