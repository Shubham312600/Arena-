package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Categories for organizing local Arena AI prompt templates. */
enum class PromptCategory(val label: String) {
    CODING("Coding"),
    REASONING("Reasoning"),
    WRITING("Writing"),
    VISION("Vision"),
    CUSTOM("Custom");

    companion object {
        fun fromName(name: String): PromptCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: CUSTOM
    }
}

/** Room entity representing a saved prompt snippet stored on-device. */
@Entity(tableName = "prompt_snippets")
data class PromptSnippet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val category: String = PromptCategory.CUSTOM.name,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
