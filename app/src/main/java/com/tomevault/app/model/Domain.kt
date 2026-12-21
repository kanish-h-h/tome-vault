package com.tomevault.app.model

data class Chapter(val n: Int, val t: String, val dur: String, val filePath: String = "")

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val hours: String,
    val progress: Float,
    val hue: Float,
    val badge: String? = null,
    val desc: String,
    val chapters: List<Chapter>,
    val folderId: String,
    val coverPath: String? = null,
    val dbId: Long = 0
)

data class Folder(
    val id: String,
    val name: String,
    val type: String,
    val count: Int,
    val desc: String,
    val books: List<Book>
)
