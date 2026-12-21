# TomeVault

A personal, offline-first audiobook & podcast player for Android that reads directly from a
user-chosen folder tree. No streaming, no accounts, no ads — the app is read-only over the
user's files (its own progress database excepted).

## Storage contract

The app's single source of truth is one root folder on the device, `AudioBooks/`:

```
AudioBooks/                        <- device root (user picks this folder once)
├── The Expanse/                   <- level 1: series / show folder
│   ├── Leviathan Wakes/           <- level 2: book / season folder
│   │   ├── cover.jpg              <- optional artwork
│   │   ├── desc.txt              <- optional description (1-3 lines)
│   │   ├── 01 - Prologue.mp3     <- level 3: chapter / episode files
│   │   └── 02 - The Cant.mp3
│   └── Caliban's War/
├── The Magnus Archives/           <- podcasts use the same 3 levels
│   └── Season 1/
│       └── Ep 101 - Angler Fish.mp3
└── Standalone Books/              <- any folder of single titles
    └── Dune/
```

Scanner rules:

- A folder is a **series** if it contains only book folders; a folder containing audio files
  directly is itself a **book** (supports flat libraries).
- Chapters are audio files, sorted **naturally** (numeric-aware: 01, 02, ... 10).
- `cover.jpg`/`cover.png` in a book folder is that book's artwork; otherwise a colored
  placeholder is generated from a hash of the name.
- `desc.txt` in a book folder is the description shown on the book screen and Info tab.
- Supported formats: mp3, m4a/m4b, opus, ogg, flac, wav.
- Prefer embedded chapter metadata (ID3 chapter frames) when present, else filenames.

## Screens

1. **Vault (Home)** — search bar, featured banner (last played), shelves: Continue Listening,
   Recently Added, Series Folders, Podcasts, each with "VIEW ALL"
2. **Listing** — "VIEW ALL" target; 3-column cover grid + filter rail (All / folders /
   Audiobooks / Podcasts) and sort
3. **Folder (Series)** — all books in a series with cover, author, runtime, description,
   progress, Play/Resume and Chapters buttons; breadcrumb `AudioBooks / Series`
4. **Book Detail** — cover, title, author, runtime, description, Play/Resume; tabs:
   Chapters (with durations) / Info (narrator, description, format, source, imported date)
5. **Player** — cover, seek bar, skip ±15s, prev/next chapter, play/pause, chapter drawer,
   speed 0.5-2x, sleep timer, bookmarks
6. **Search** — searches folders + items, type filter chips

Global: persistent mini-player above the bottom nav (Vault / Search / Player).

## Roadmap

- **Phase 1 (MVP)** — folder picker (SAF), scan + library index, Vault home, book detail,
  player core, position persistence, progress bars, mini-player + notification, playback
  speed, sleep timer
- **Phase 2** — bookmarks, full-text search, sort options, cover art + placeholders,
  theme polish, finished tracking
- **Phase 3** — queue/playlists, equalizer, Android Auto, m4b embedded chapters, widget,
  progress backup/restore, optional epub pairing

## Data model (Room)

- `Folder(id, path, name, parentFolderId, type: SERIES|BOOK|ROOT, sortOrder)`
- `Book(id, folderId, title, author, description, coverPath, totalDurationMs, addedAt, lastPlayedAt)`
- `Chapter(id, bookId, filePath, index, title, durationMs)`
- `Progress(bookId PK, chapterId, positionMs, updatedAt, speed, completedFlag)`
- `Bookmark(id, bookId, chapterId, positionMs, label, createdAt)`
- `Settings(rootUri, sleepDefaultMin, theme)`

Derived: book progress = (completed chapters + current position) / total duration;
folder progress = average of its books.

## Tech stack

- Kotlin + Jetpack Compose (Material 3, dark theme)
- Media3 / ExoPlayer with `MediaSessionService` for background playback and notification
- Room for the index / progress / bookmarks; SAF (`ACTION_OPEN_DOCUMENT_TREE`) for access
- minSdk 26, targetSdk latest

## Design tokens

| Token | Value | Use |
| --- | --- | --- |
| Background | `#0d0d0f` | App background |
| Panel | `#15161a` / `#1d1e24` | Cards, bars |
| Line | `#2a2c34` | Borders, dividers |
| Gold | `#c9a227` | Accents, active states |
| Red | `#b03434` → `#7a2020` | Primary buttons (gradient) |
| Text | `#ece8dd` / dim `#8b8b93` | Primary / secondary text |
| Progress | red→gold gradient | All progress indicators |

Serif (Georgia) for titles, sans for UI labels; pill chips for filters, breadcrumbs on every
sub-screen; cover placeholder = radial gradient tinted by name hash with title/author typeset.

## Build order

1. Skeleton: Compose app, bottom nav, placeholder screens
2. Scanner: root folder picker, recursive scan, Room insert
3. Library UI: shelves, listing grid, folder/book screens
4. Playback: ExoPlayer, seek, position persistence, mini-player, notification
5. Player polish: speed, sleep timer, bookmarks, ±15s
6. Search + sort + progress aggregation

## Non-goals

No streaming, no DRM, no cloud sync, no accounts, no ads or analytics, no in-app folder
editing.
