package com.tomevault.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tomevault.app.data.LibraryRepository
import com.tomevault.app.data.SettingsStore
import com.tomevault.app.data.db.AppDatabase
import com.tomevault.app.data.db.BookEntity
import com.tomevault.app.data.db.ChapterEntity
import com.tomevault.app.data.db.FolderEntity
import com.tomevault.app.data.db.ProgressEntity
import com.tomevault.app.data.scanner.LibraryScanner
import com.tomevault.app.model.Book
import com.tomevault.app.model.Chapter
import com.tomevault.app.model.Folder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = LibraryRepository(
        context = application,
        db = AppDatabase.get(application),
        settings = SettingsStore(application),
        scanner = LibraryScanner()
    )

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning

    private val _rootPath = MutableStateFlow(repo.rootPath())
    val rootPath: StateFlow<String?> = _rootPath

    private data class LibrarySnapshot(
        val folders: List<FolderEntity>,
        val books: List<BookEntity>,
        val chapters: List<ChapterEntity>,
        val progress: Map<Long, ProgressEntity>
    )

    private val snapshot: StateFlow<LibrarySnapshot> = combine(
        repo.foldersWithBooks(),
        repo.chaptersAll(),
        repo.progress()
    ) { (folders, books), chapters, progress ->
        LibrarySnapshot(folders, books, chapters, progress.associateBy { it.bookId })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibrarySnapshot(emptyList(), emptyList(), emptyList(), emptyMap()))

    val folders: StateFlow<List<Folder>> = snapshot
        .combine(_rootPath) { s, _ -> s.toDomainFolders() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBooks: StateFlow<List<Book>> = snapshot
        .combine(_rootPath) { s, _ -> s.toDomainBooks() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun LibrarySnapshot.toDomainFolders(): List<Folder> {
        val booksByFolder = books.groupBy { it.folderId }
        return folders.map { f ->
            val domainBooks = (booksByFolder[f.id] ?: emptyList())
                .sortedBy { it.title }
                .map { it.toDomain(chapters.filter { c -> c.bookId == it.id }) }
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

    private fun LibrarySnapshot.toDomainBooks(): List<Book> =
        books.map { it.toDomain(chapters.filter { c -> c.bookId == it.id }) }

    private fun BookEntity.toDomain(bookChapters: List<ChapterEntity>): Book = Book(
        id = id.toString(),
        title = title,
        author = author,
        hours = LibraryRepository.formatDuration(totalDurationMs),
        progress = LibraryRepository.progressFraction(this, bookChapters, progress[id]),
        hue = hue.toFloat(),
        badge = if (isPodcast) "PODCAST" else null,
        desc = description.ifBlank { "No description" },
        chapters = bookChapters.map {
            Chapter(
                n = it.chapterIndex,
                t = it.title,
                dur = LibraryRepository.formatDuration(it.durationMs),
                filePath = it.filePath
            )
        },
        folderId = folderId.toString(),
        coverPath = coverPath,
        dbId = id
    )

    fun findFolder(id: String): Folder? = folders.value.firstOrNull { it.id == id }

    fun findBook(id: String): Book? = allBooks.value.firstOrNull { it.id == id }

    fun setRoot(path: String) {
        repo.setRootPath(path)
        _rootPath.value = path
        rescan()
    }

    fun rescan() {
        if (_scanning.value) return
        viewModelScope.launch {
            _scanning.value = true
            try {
                repo.rescan()
            } finally {
                _scanning.value = false
            }
        }
    }
}
