package com.tomevault.app.data

import android.content.Context
import com.tomevault.app.data.db.AppDatabase
import com.tomevault.app.data.db.BookEntity
import com.tomevault.app.data.db.ChapterEntity
import com.tomevault.app.data.db.FolderEntity
import com.tomevault.app.data.db.ProgressEntity
import com.tomevault.app.data.scanner.LibraryScanner
import com.tomevault.app.model.Book
import com.tomevault.app.model.Chapter
import com.tomevault.app.model.Folder
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

class LibraryRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val settings: SettingsStore,
    private val scanner: LibraryScanner
) {
    val settingsStore get() = settings

    fun foldersWithBooks(): Flow<Pair<List<FolderEntity>, List<BookEntity>>> =
        db.folderDao().all().combine(db.bookDao().all()) { folders, books -> folders to books }

    fun progress(): Flow<List<ProgressEntity>> = db.progressDao().all()

    suspend fun chapters(bookId: Long): List<ChapterEntity> = db.chapterDao().byBook(bookId)

    fun chaptersFlow(bookId: Long) = db.chapterDao().byBookFlow(bookId)

    fun chaptersAll() = db.chapterDao().all()

    suspend fun book(bookId: Long): BookEntity? = db.bookDao().byId(bookId)

    suspend fun folder(folderId: Long): FolderEntity? = db.folderDao().byId(folderId)

    suspend fun saveProgress(entity: ProgressEntity) = db.progressDao().upsert(entity)

    suspend fun progressFor(bookId: Long): ProgressEntity? = db.progressDao().byBook(bookId)

    fun rootPath(): String? = settings.getRootPath()

    fun setRootPath(path: String) = settings.setRootPath(path)

    suspend fun rescan(): Unit = withContext(Dispatchers.IO) {
        val rootPath = settings.getRootPath() ?: return@withContext
        val root = File(rootPath)
        if (!root.isDirectory) return@withContext
        val scanned = scanner.scan(root)

        val folderDao = db.folderDao()
        val bookDao = db.bookDao()
        val chapterDao = db.chapterDao()
        val progressDao = db.progressDao()

        bookDao.clear()
        chapterDao.clear()
        folderDao.clear()

        val seriesNames = scanned.mapNotNull { it.seriesName }.distinct()
        val folderIds = HashMap<String, Long>()
        seriesNames.forEachIndexed { index, name ->
            val id = folderDao.insertAll(
                listOf(
                    FolderEntity(
                        path = "",
                        name = name,
                        parentFolderId = null,
                        type = "SERIES",
                        sortOrder = index
                    )
                )
            ).first()
            folderIds[name] = id
        }

        scanned.forEach { s ->
            val seriesId = s.seriesName?.let { folderIds[it] }
                ?: folderIds.getOrPut("__root__") {
                    folderDao.insertAll(
                        listOf(
                            FolderEntity(
                                path = "",
                                name = "Standalone Books",
                                parentFolderId = null,
                                type = "SERIES",
                                sortOrder = seriesNames.size
                            )
                        )
                    ).first()
                }
            val bookId = bookDao.insertAll(
                listOf(
                    BookEntity(
                        folderId = seriesId,
                        title = s.title,
                        author = s.author,
                        description = s.description,
                        coverPath = s.coverPath,
                        totalDurationMs = s.chapters.sumOf { it.durationMs },
                        hue = s.hue,
                        isPodcast = false,
                        addedAt = File(s.folderPath).lastModified()
                    )
                )
            ).first()
            chapterDao.insertAll(
                s.chapters.map {
                    ChapterEntity(
                        bookId = bookId,
                        filePath = it.filePath,
                        chapterIndex = it.chapterIndex,
                        title = it.title,
                        durationMs = it.durationMs
                    )
                }
            )
        }
        progressDao.clear()
    }

    fun mapToDomain(
        folders: List<FolderEntity>,
        books: List<BookEntity>,
        progress: Map<Long, Float>
    ): List<Folder> {
        val booksByFolder = books.groupBy { it.folderId }
        return folders.map { f ->
            val domainBooks = (booksByFolder[f.id] ?: emptyList())
                .sortedBy { it.title }
                .map { b ->
                    Book(
                        id = b.id.toString(),
                        title = b.title,
                        author = b.author,
                        hours = formatDuration(b.totalDurationMs),
                        progress = progress[b.id] ?: 0f,
                        hue = b.hue.toFloat(),
                        badge = if (b.isPodcast) "PODCAST" else null,
                        desc = b.description.ifBlank { "No description" },
                        chapters = emptyList(),
                        folderId = f.id.toString(),
                        coverPath = b.coverPath,
                        dbId = b.id
                    )
                }
            Folder(
                id = f.id.toString(),
                name = f.name,
                type = if (domainBooks.any { it.badge != null }) "podcasts" else "audiobooks",
                count = domainBooks.size,
                desc = "${domainBooks.size} items",
                books = domainBooks
            )
        }
    }

    companion object {
        fun formatDuration(ms: Long): String {
            if (ms <= 0) return "--:--"
            val totalMinutes = ms / 60000
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            return "${h}h ${m}m"
        }

        fun progressFraction(
            book: BookEntity,
            chapters: List<ChapterEntity>,
            progress: ProgressEntity?
        ): Float {
            if (book.totalDurationMs <= 0 || chapters.isEmpty()) return 0f
            if (progress == null) return 0f
            val completed = chapters.filter { it.chapterIndex < progress.chapterIndex }
                .sumOf { it.durationMs }
            return ((completed + progress.positionMs).toFloat() / book.totalDurationMs)
                .coerceIn(0f, 1f)
        }
    }
}
