package com.example.listo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Query("SELECT * FROM smart_notes")
    suspend fun getAllNotes(): List<NoteEntity>

    @Query("SELECT * FROM smart_notes WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteEntity?

    // Lexical SQL LIKE matching across note title, content, or tag fields
    @Query("SELECT * FROM smart_notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%'")
    suspend fun searchLexicalNotes(query: String): List<NoteEntity>
}
