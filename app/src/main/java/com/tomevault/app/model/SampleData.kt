package com.tomevault.app.model

data class Chapter(val n: Int, val t: String, val dur: String)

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
    val folderId: String
)

data class Folder(
    val id: String,
    val name: String,
    val type: String,
    val count: Int,
    val desc: String,
    val books: List<Book>
)

object SampleData {
    val folders: List<Folder> = listOf(
        Folder(
            id = "expanse", name = "The Expanse", type = "audiobooks", count = 3,
            desc = "Sci-fi series · 3 books",
            books = listOf(
                Book(
                    id = "lw", title = "Leviathan Wakes", author = "James S. A. Corey",
                    hours = "19h 36m", progress = 0.62f, hue = 210f, folderId = "expanse",
                    desc = "When Captain Holden's ice-hauler answers a distress call, he and Detective Miller unravel a conspiracy that could shatter the solar system's fragile peace.",
                    chapters = listOf(
                        Chapter(1, "Prologue: Julie", "22:10"),
                        Chapter(2, "The Cant", "41:05"),
                        Chapter(3, "Ceres Station", "38:42"),
                        Chapter(4, "Scopuli", "52:18"),
                        Chapter(5, "Eros", "47:56"),
                        Chapter(6, "The Rocinante", "34:04")
                    )
                ),
                Book(
                    id = "cw", title = "Caliban's War", author = "James S. A. Corey",
                    hours = "20h 12m", progress = 0f, hue = 195f, folderId = "expanse",
                    desc = "Mars, Earth and the Belt inch toward open war over Ganymede while a desperate search for a missing child pulls three unlikely allies together.",
                    chapters = listOf(
                        Chapter(1, "Bobbi", "31:10"),
                        Chapter(2, "Ganymede", "44:05"),
                        Chapter(3, "Avasarala", "36:42"),
                        Chapter(4, "The Arboghast", "49:18")
                    )
                ),
                Book(
                    id = "ag", title = "Abaddon's Gate", author = "James S. A. Corey",
                    hours = "18h 50m", progress = 0f, hue = 230f, folderId = "expanse",
                    desc = "The crew of the Rocinante follows the alien gate into the slow zone, where humanity's factions must decide who controls the door to a thousand worlds.",
                    chapters = listOf(
                        Chapter(1, "The Ring", "29:10"),
                        Chapter(2, "Behemoth", "42:05"),
                        Chapter(3, "Slow Zone", "40:42")
                    )
                )
            )
        ),
        Folder(
            id = "magnus", name = "The Magnus Archives", type = "podcasts", count = 2,
            desc = "Horror podcast · 2 seasons",
            books = listOf(
                Book(
                    id = "s1", title = "Season 1", author = "Rusty Quill",
                    hours = "24h 05m", progress = 0.34f, hue = 280f, badge = "PODCAST", folderId = "magnus",
                    desc = "Archivist Jonathan Sims records statements of the strange and impossible. Each episode is a self-contained horror story feeding a much larger mystery.",
                    chapters = listOf(
                        Chapter(1, "Ep 101 — Angler Fish", "24:10"),
                        Chapter(2, "Ep 102 — Escape Room", "21:05"),
                        Chapter(3, "Ep 103 — Large Magellanic Cloud", "23:42"),
                        Chapter(4, "Ep 104 — Wildfire", "24:18"),
                        Chapter(5, "Ep 105 — Do Not Open", "25:56")
                    )
                ),
                Book(
                    id = "s2", title = "Season 2", author = "Rusty Quill",
                    hours = "22h 40m", progress = 0f, hue = 300f, badge = "PODCAST", folderId = "magnus",
                    desc = "The Archivist's scars deepen as new statements surface. Something is watching the institute from the gaps between the episodes.",
                    chapters = listOf(
                        Chapter(1, "Ep 201 — Alone", "24:10"),
                        Chapter(2, "Ep 202 — Dig", "22:05"),
                        Chapter(3, "Ep 203 — Impurity", "23:42")
                    )
                )
            )
        ),
        Folder(
            id = "standalone", name = "Standalone Books", type = "audiobooks", count = 3,
            desc = "Single titles · no series",
            books = listOf(
                Book(
                    id = "hm", title = "Project Hail Mary", author = "Andy Weir",
                    hours = "16h 10m", progress = 0.87f, hue = 40f, folderId = "standalone",
                    desc = "A lone astronaut wakes on a spaceship with no memory, a dead crew, and a last-ditch mission to save Earth from an extinction-level microbe.",
                    chapters = listOf(
                        Chapter(1, "Two Kilometers of Regolith", "34:10"),
                        Chapter(2, "The Blip-A", "41:05"),
                        Chapter(3, "Rocky", "44:42"),
                        Chapter(4, "Astrophage", "38:18")
                    )
                ),
                Book(
                    id = "dp", title = "Dune", author = "Frank Herbert",
                    hours = "21h 08m", progress = 0f, hue = 25f, folderId = "standalone",
                    desc = "On the desert planet Arrakis, young Paul Atreides is drawn into a war of prophecy, betrayal and control over the galaxy's most valuable substance.",
                    chapters = listOf(
                        Chapter(1, "Book I: Dune", "1:04:10"),
                        Chapter(2, "Muad'Dib", "58:05"),
                        Chapter(3, "The Prophet", "1:02:42")
                    )
                ),
                Book(
                    id = "md", title = "Meditations", author = "Marcus Aurelius",
                    hours = "7h 45m", progress = 0.1f, hue = 0f, folderId = "standalone",
                    desc = "The private notebooks of a Roman emperor on duty, mortality and self-mastery, read as short, timeless meditations.",
                    chapters = listOf(
                        Chapter(1, "Book One", "34:10"),
                        Chapter(2, "Book Two", "28:05"),
                        Chapter(3, "Book Three", "31:42")
                    )
                )
            )
        )
    )

    val allBooks: List<Book> = folders.flatMap { f -> f.books }

    fun findFolder(id: String): Folder? = folders.firstOrNull { it.id == id }

    fun findBook(id: String): Book? = allBooks.firstOrNull { it.id == id }
}
