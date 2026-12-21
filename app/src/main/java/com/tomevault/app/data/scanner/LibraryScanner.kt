package com.tomevault.app.data.scanner

import android.media.MediaMetadataRetriever
import java.io.File

data class ScannedChapter(
    val filePath: String,
    val chapterIndex: Int,
    val title: String,
    val durationMs: Long
)

data class ScannedBook(
    val folderPath: String,
    val seriesName: String?,
    val title: String,
    val author: String,
    val description: String,
    val coverPath: String?,
    val hue: Int,
    val chapters: List<ScannedChapter>
)

object AudioFormats {
    val extensions = setOf("mp3", "m4a", "m4b", "opus", "ogg", "flac", "wav")
}

class LibraryScanner {

    fun scan(root: File): List<ScannedBook> {
        if (!root.isDirectory) return emptyList()
        val books = mutableListOf<ScannedBook>()
        val topDirs = root.listFiles()?.filter { it.isDirectory }?.sortedByNatural { it.name } ?: return emptyList()

        for (dir in topDirs) {
            if (hasAudio(dir)) {
                books += scanBook(dir, seriesName = null)
            } else {
                val subDirs = dir.listFiles()?.filter { it.isDirectory }?.sortedByNatural { it.name } ?: continue
                for (bookDir in subDirs) {
                    if (hasAudio(bookDir)) {
                        books += scanBook(bookDir, seriesName = dir.name)
                    }
                }
            }
        }
        return books
    }

    private fun hasAudio(dir: File): Boolean =
        dir.listFiles()?.any { it.isFile && it.extension.lowercase() in AudioFormats.extensions } == true

    private fun scanBook(dir: File, seriesName: String?): ScannedBook {
        val audioFiles = dir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in AudioFormats.extensions }
            ?.sortedByNatural { it.name }
            ?: emptyList()

        val retriever = MediaMetadataRetriever()
        val chapters = audioFiles.mapIndexed { index, file ->
            val (title, durationMs) = try {
                retriever.setDataSource(file.absolutePath)
                val metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                (metaTitle?.takeIf { it.isNotBlank() } ?: file.nameWithoutExtension) to
                    (dur?.toLongOrNull() ?: 0L)
            } catch (_: Exception) {
                file.nameWithoutExtension to 0L
            }
            ScannedChapter(file.absolutePath, index + 1, title, durationMs)
        }
        try { retriever.release() } catch (_: Exception) { }

        val meta = if (audioFiles.isNotEmpty()) {
            try {
                val r = MediaMetadataRetriever()
                r.setDataSource(audioFiles.first().absolutePath)
                val artist = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?: r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
                val album = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                r.release()
                artist to album
            } catch (_: Exception) {
                null to null
            }
        } else null to null

        val desc = dir.listFiles()
            ?.firstOrNull { it.isFile && it.name.equals("desc.txt", ignoreCase = true) }
            ?.readText()
            ?.trim()
            ?.let { if (it.length > 400) it.take(400) + "…" else it }
            ?: ""

        val cover = dir.listFiles()?.firstOrNull {
            it.isFile && (it.name.equals("cover.jpg", ignoreCase = true) ||
                it.name.equals("cover.png", ignoreCase = true))
        }?.absolutePath

        return ScannedBook(
            folderPath = dir.absolutePath,
            seriesName = seriesName,
            title = dir.name,
            author = meta.first?.takeIf { it.isNotBlank() } ?: (meta.second ?: "Unknown"),
            description = desc,
            coverPath = cover,
            hue = hueFromName(dir.name),
            chapters = chapters
        )
    }

    companion object {
        fun hueFromName(name: String): Int =
            ((name.lowercase().hashCode() % 360) + 360) % 360
    }
}

private fun <T> List<T>.sortedByNatural(selector: (T) -> String): List<T> =
    sortedWith(compareBy(selector, NaturalOrderComparator))

object NaturalOrderComparator : Comparator<String> {
    override fun compare(a: String, b: String): Int {
        var i = 0
        var j = 0
        while (i < a.length && j < b.length) {
            val ca = a[i]
            val cb = b[j]
            if (ca.isDigit() && cb.isDigit()) {
                var ai = i
                var aj = j
                while (ai < a.length && a[ai].isDigit()) ai++
                while (aj < b.length && b[aj].isDigit()) aj++
                val na = a.substring(i, ai).trimStart('0').ifEmpty { "0" }
                val nb = b.substring(j, aj).trimStart('0').ifEmpty { "0" }
                val lenCmp = na.length.compareTo(nb.length)
                if (lenCmp != 0) return lenCmp
                val numCmp = na.compareTo(nb)
                if (numCmp != 0) return numCmp
                i = ai
                j = aj
            } else {
                val c = ca.lowercase().compareTo(cb.lowercase())
                if (c != 0) return c
                i++
                j++
            }
        }
        return (a.length - i).compareTo(b.length - j)
    }
}
