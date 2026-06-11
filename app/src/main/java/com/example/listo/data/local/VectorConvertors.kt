package com.example.listo.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.ByteBuffer

class VectorConvertors {

    // Converts vector coordinates list to binaryByteArray blob
    @TypeConverter
    fun fromFloatList(list: List<Float>?): ByteArray? {
        if (list == null) return null
        val buffer = ByteBuffer.allocate(list.size * 4) // 4 bytes per Float coordinate
        for (f in list) buffer.putFloat(f)
        return buffer.array()
    }

    // Restores binary ByteArray blob back to vector coordinates list
    @TypeConverter
    fun toFloatList(byteArray: ByteArray?): List<Float>? {
        if (byteArray == null) return null
        val buffer = ByteBuffer.wrap(byteArray)
        val list = ArrayList<Float>(byteArray.size / 4)
        while (buffer.hasRemaining()) {
            list.add(buffer.float)
        }
        return list
    }

    // Converts list of string tags to a JSON string
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        if (value == null) return null
        return Json.encodeToString(value)
    }

    // Restores JSON string back to list of string tags
    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        if (value == null) return null
        return try {
            Json.decodeFromString<List<String>>(value)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
