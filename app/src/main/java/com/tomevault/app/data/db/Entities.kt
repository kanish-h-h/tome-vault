package com.tomevault.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val path: String,
    val name: String,
    val parentFolderId: Long?,
    val type: String,
    val sortOrder: Int
)

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val folderId: Long,
    val title: String,
    val author: String,
    val description: String,
    val coverPath: String?,
    val totalDurationMs: Long,
    val hue: Int,
    val isPodcast: Boolean,
    val addedAt: Long
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Long,
    val filePath: String,
    val chapterIndex: Int,
    val title: String,
    val durationMs: Long
)

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val bookId: Long,
    val chapterIndex: Int,
    val positionMs: Long,
    val updatedAt: Long,
    val speed: Float,
    val completedFlag: Boolean
)
