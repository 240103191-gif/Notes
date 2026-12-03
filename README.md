# Notes

A simple Android app for writing, organizing, and exporting personal notes. You can view all your notes in a two-column grid, read a random quote at the top of the home screen, mark important notes as favourites, move unwanted notes to the recycle bin with automatic WorkManager cleanup, switch between dark and light themes, and export any note as a plain `.txt` file to your phone.

## Main Features

- Show all active notes in a 2-column grid with a top menu (`Theme`, `Recycle bin`, `Favourites`)
- Create a new note with a title, text, and optional favourite flag
- Open a note on the detail screen to view, edit, toggle favourite status, or use the top bar menu (`⋮`)
- Export any non-empty note as a UTF-8 `.txt` file via Android Storage Access Framework (`CreateDocument`) on `Dispatchers.IO`, with safe filename formatting and dismissible status feedback
- Favourites screen for quick access to starred notes
- Recycle bin screen to restore deleted notes, delete them permanently, or empty the entire recycle bin from the top bar menu (`⋮`)
- Background recycle bin cleanup with WorkManager (`RecycleBinCleanupWorker`): schedules a daily periodic `CoroutineWorker` on app startup to remove notes deleted more than 7 days ago, and runs an immediate `OneTimeWorkRequest` when choosing `Empty recycle bin`
- Full local CRUD persistence with Room database
- Random quote card on the home screen loaded from a remote REST API (`dummyjson.com`) with independent retry support
- Dark and light themes with a Material 3 modal bottom sheet and persistent selection in Preferences DataStore
- Shimmer loading, empty state, and error state with retry handling (`LoadState`)

## Technologies Used

- Kotlin
- Kotlin Coroutines and StateFlow
- Jetpack Compose (Material 3)
- ViewModel and Type-Safe Jetpack Navigation
- Koin
- Room
- Preferences DataStore
- WorkManager (`CoroutineWorker`, `PeriodicWorkRequest`, `OneTimeWorkRequest`)
- Storage Access Framework (`ActivityResultContracts.CreateDocument` and `ContentResolver`)
- Retrofit and OkHttp
- Kotlinx Serialization

## Architecture

The project uses MVVM and Clean Architecture in a single `:app` module. The code is organized into four main packages:

- `domain` - pure Kotlin models (`Note`, `Quote`, `AppTheme`, `NoteExportDocument`, `NoteExportState`, `Result`, `LoadState`) and repository interfaces (`NoteRepository`, `NoteExportRepository`, `RecycleBinCleanupRepository`, `QuoteRepository`, `ThemeRepository`)
- `data` - local Room database for notes (`AppDatabase`, `NoteDao`, `NoteEntity`, `NoteMapper`, `NoteRepositoryImpl`), WorkManager background cleanup (`RecycleBinCleanupWorker`, `RecycleBinCleanupRepositoryImpl`), UTF-8 `.txt` export via `ContentResolver` (`NoteExportRepositoryImpl`), Preferences DataStore for theme storage (`ThemeRepositoryImpl`), and remote Retrofit API for quotes (`QuoteApi`, `QuoteDto`, `QuoteMapper`, `QuoteRepositoryImpl`)
- `di` - Koin setup (`AppModule`) for database, network, DataStore, `WorkManager`, `ContentResolver`, repositories, `AppNavigator`, and ViewModels
- `presentation` - Compose screens (`NoteListScreen`, `NoteCreateScreen`, `NoteDetailScreen`, `FavouritesScreen`, `RecycleBinScreen`), theme bottom sheet (`ThemeChangeBottomSheet`), ViewModels, type-safe navigation, Material 3 dark/light theme, and reusable UI components (`TitleTopBar`, `CollectionTopBar`, `NoteItemCard`, `DocumentExportEffect`, `Shimmer`)

## Build & Run

1. Open the project in Android Studio or run `./gradlew assembleDebug` from the project root.
2. Run `:app` on an Android device or emulator with Android 8.0 (API 26) or higher.

## Screenshots

### Home Screen, Themes & Quote States

| Shimmer Loading | Empty Notes | Quote Error (Offline) | Quote Retry Shimmer |
| :---: | :---: | :---: | :---: |
| ![Home Shimmer](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/notes-shimmer.png) | ![Empty Notes](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/notes-empty.png) | ![Quote Error](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/notes-quote-error.png) | ![Quote Retry Shimmer](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/notes-quote-shimmer.png) |

| Dark Theme | Light Theme | Top Menu | Theme Bottom Sheet |
| :---: | :---: | :---: | :---: |
| ![Dark Theme](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/notes-list-dark.png) | ![Light Theme](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/notes-list-light.png) | ![Top Menu](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/notes-menu.png) | ![Theme Bottom Sheet](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/theme-bottom-sheet.png) |

### Create, Edit & Export to TXT

| Create Note (Empty) | Create Note (Filled) | Detail Shimmer |
| :---: | :---: | :---: |
| ![Create Empty](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/note-create-empty.png) | ![Create Filled](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/note-create.png) | ![Detail Shimmer](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/note-detail-shimmer.png) |

| Detail Actions Menu | System File Picker | Exported Status | Exported TXT File |
| :---: | :---: | :---: | :---: |
| ![Detail Menu](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/note-detail-menu.png) | ![System Picker](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/note-export-picker.png) | ![Exported Status](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/note-export.png) | ![Exported TXT](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/exported-note.png) |

### Favourites & Recycle Bin

| Favourites Shimmer | Favourites Empty | Favourites List |
| :---: | :---: | :---: |
| ![Favourites Shimmer](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/favourites-shimmer.png) | ![Favourites Empty](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/favourites-empty.png) | ![Favourites List](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/favourites.png) |

| Recycle Bin Shimmer | Recycle Bin Empty | Recycle Bin List | Recycle Bin Menu |
| :---: | :---: | :---: | :---: |
| ![Recycle Bin Shimmer](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/recycle-bin-shimmer.png) | ![Recycle Bin Empty](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/recycle-bin-empty.png) | ![Recycle Bin List](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/recycle-bin.png) | ![Recycle Bin Menu](https://raw.githubusercontent.com/240103191-gif/Notes/main/screenshots/recycle-bin-menu.png) |

## Team Members & Contributions

- **Kamila Bizhanova** - sole developer (100% contribution across all project stages):
  - **UI & Navigation:** Designed the Material 3 dark and light themes, reusable Compose components, shimmer loading skeletons, and all screens (`NoteListScreen`, `NoteCreateScreen`, `NoteDetailScreen`, `FavouritesScreen`, `RecycleBinScreen`, `ThemeChangeBottomSheet`) with type-safe Jetpack Navigation (`AppNavigator` and `AppNavHost`).
  - **Networking & State Management:** Integrated the remote quote REST API using Retrofit, OkHttp, and Kotlinx Serialization, and implemented `StateFlow` ViewModels with unified `LoadState` (`Loading`, `Empty`, `Success`, `Error`) and retry handling.
  - **Local Database (Room):** Implemented `AppDatabase`, `NoteDao`, `NoteEntity`, and `NoteMapper` supporting full CRUD operations, favourite notes filtering, soft/hard deletion with `deleted_at` timestamps, and recycle bin cleanup queries.
  - **Theme Persistence (DataStore):** Implemented `ThemeRepositoryImpl` backed by Preferences DataStore to save and observe the selected dark or light app theme across launches.
  - **Background Cleanup (WorkManager):** Implemented `RecycleBinCleanupWorker` (`CoroutineWorker` with Koin injection on `Dispatchers.IO`) and `RecycleBinCleanupRepositoryImpl` to schedule daily 7-day expiration cleanup on startup (`PeriodicWorkRequest`) and execute on-demand clearing (`OneTimeWorkRequest`) from the recycle bin overflow menu.
  - **TXT Note Export & Final Integration:** Implemented safe `.txt` document formatting (`NoteExportDocument`), UTF-8 file writing via Android Storage Access Framework (`CreateDocument` and `ContentResolver` on `Dispatchers.IO`), the detail screen overflow actions menu, and dismissible export status feedback.
