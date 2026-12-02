package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Data Access Object for local Arena AI prompt snippets. */
@Dao
interface PromptSnippetDao {
    @Query("SELECT * FROM prompt_snippets ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<PromptSnippet>>

    @Query("SELECT COUNT(*) FROM prompt_snippets")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snippet: PromptSnippet): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(snippets: List<PromptSnippet>)

    @Update
    suspend fun update(snippet: PromptSnippet)

    @Query("UPDATE prompt_snippets SET isPinned = NOT isPinned, updatedAt = :timestamp WHERE id = :id")
    suspend fun togglePin(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM prompt_snippets WHERE id = :id")
    suspend fun deleteById(id: Long)
}
