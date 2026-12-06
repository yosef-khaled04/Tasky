<div align="center">

# 📋 Tasky

**A field-task manager Android app built with Java and Room Database**

[![Build APK](https://github.com/yosef-khaled04/Tasky/actions/workflows/android.yml/badge.svg)](https://github.com/yosef-khaled04/Tasky/actions/workflows/android.yml)
![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/language-Java-orange?logo=openjdk&logoColor=white)
![Database](https://img.shields.io/badge/database-Room-4285F4)

[⬇️ Download the latest APK](https://github.com/yosef-khaled04/Tasky/releases/latest)

</div>

---

## 📖 About

Tasky lets the user add field tasks (title, site location, status and an optional photo) and move each task through its workflow: **Pending → In Progress → Completed**.

All data is stored locally with **Room Database**, so changes stay on the device even after the app is closed.

The project was built as part of the **Advanced App Development** course (Software Development Department, UCAS). It covers moving from raw SQLite to Room, database migrations, doing database and file work on a background thread, picking and storing images, localization, and CI/CD.

## 🎨 Design

The screens were designed in Figma before coding: task list with FAB, empty state, add task form (validation and photo), and task details.

👉 [Open the Figma design](https://www.figma.com/design/n0pNn1qxeWTTuJRgDhCu6S/Tasky-%E2%80%93-Assignment-1-Screens?node-id=4-184)

## ✨ Features

- 📃 Task list built with `RecyclerView` and Material cards, with a photo thumbnail and a colored status
- ➕ **Floating Action Button** opens the **Add Task** screen
- 📝 Add Task form: title, location, status dropdown, with validation errors shown on the field
- 🖼️ Optional **photo** for each task, chosen with the Android **Photo Picker** (no storage permission needed)
- 🔍 Details screen with the large photo and buttons to update the status
- 🗂️ Empty state message when there are no tasks; newest tasks appear first
- 💾 Local storage with **Room** (Entity, DAO, singleton Database) and a **migration** from v1 to v2 that keeps existing data
- 🧵 All database and file work runs on a **background thread** (`ExecutorService`); results come back to the UI thread via a `Handler`
- 🌍 **Arabic and English** UI with full **RTL** support
- 🤖 **GitHub Actions** builds the APK on every push and publishes a release on every version tag

## 🏗️ Architecture

```
┌──────────────────────────┐
│  MainActivity            │   UI only: no direct database queries
│  AddTaskActivity         │
│  TaskDetailActivity      │
└────────────┬─────────────┘
             │ callbacks
┌────────────▼─────────────┐
│  TaskRepository          │   ExecutorService (background) + Handler (main thread)
│  ImageStorage            │   copies the picked photo into internal storage
└────────────┬─────────────┘
             │
┌────────────▼─────────────┐
│  TaskDao (@Dao)          │   insert / update / delete / query / updateStatus
└────────────┬─────────────┘
             │
┌────────────▼─────────────┐
│  AppDatabase (Singleton) │   volatile + synchronized (double-checked locking)
│  TaskEntity  (@Entity)   │   table: tasks (version 2: + imagePath)
└──────────────────────────┘
```

## 📂 Project Structure

```
app/src/main/
├── java/com/example/tasky/
│   ├── TaskEntity.java          # @Entity: the "tasks" table
│   ├── TaskDao.java             # @Dao: database operations
│   ├── AppDatabase.java         # @Database: singleton + migration 1 → 2
│   ├── TaskRepository.java      # runs DAO calls off the main thread
│   ├── ImageStorage.java        # copies a picked photo into the app's files
│   ├── TaskAdapter.java         # RecyclerView adapter
│   ├── StatusUtils.java         # translates stored status for display
│   ├── MainActivity.java        # task list screen + FAB
│   ├── AddTaskActivity.java     # add task form + photo picker
│   └── TaskDetailActivity.java  # task details, photo, status buttons
└── res/
    ├── drawable/                # ic_add, ic_add_photo
    ├── layout/                  # activity_main, item_task, activity_add_task, activity_task_detail
    ├── values/strings.xml       # English strings
    └── values-ar/strings.xml    # Arabic strings
```

## 🛠️ Tech Stack

| Area | Technology |
|---|---|
| Language | Java 11 |
| Min / Target SDK | 24 / 37 |
| Local database | Room 2.6.1 (`room-runtime` + `room-compiler` via `annotationProcessor`) |
| Images | Photo Picker (`ActivityResultContracts.PickVisualMedia`) + **Glide 4.16.0** for loading |
| UI | XML layouts, RecyclerView, Material Components (FAB, TextInputLayout, exposed dropdown) |
| Concurrency | `ExecutorService` + `Handler(Looper.getMainLooper())` |
| Build | Gradle (Kotlin DSL), JDK 25 toolchain |
| CI/CD | GitHub Actions |

## 🌍 Localization

- Every UI string lives in `strings.xml`, and `values-ar/strings.xml` holds the Arabic translation.
- Task status is **stored in the database as a fixed English key** (`Pending`, `In Progress`, `Completed`). It is translated only when shown on screen (`StatusUtils`), so stored data stays the same whatever the device language is.
- To try it, set the device or emulator language to **Arabic**. The layout flips to right-to-left automatically.

## 🤖 CI/CD

The workflow in [`.github/workflows/android.yml`](.github/workflows/android.yml):

1. Runs on every push (and can also be started manually).
2. Sets up JDK 25 and Gradle, then runs `./gradlew assembleDebug`.
3. Uploads the debug APK as a build artifact.
4. On tags matching `v*` (for example `v1.0`), publishes a **GitHub Release** with the APK attached.

To publish a new version:

```bash
git tag v1.1
git push origin v1.1
```

## 🚀 Getting Started

**Requirements:** Android Studio (recent version) and JDK 25. Android Studio downloads the toolchain automatically if it's missing.

```bash
git clone https://github.com/yosef-khaled04/Tasky.git
```

1. Open the project in Android Studio and let Gradle sync.
2. Run the app on an emulator or a device (▶️).
3. The list starts empty: tap **+** to add your first task.

Or just install the APK from the [latest release](https://github.com/yosef-khaled04/Tasky/releases/latest).

## 🌿 Git Workflow

Each feature is developed on its own branch and merged through a Pull Request:

| Branch | Purpose |
|---|---|
| `main` | Stable baseline |
| `feature/room-database-migration` | Room persistence (course assignment) |
| `feature/arabic-localization` | Arabic strings and RTL support |
| `feature/github-actions-apk` | CI workflow and APK releases |
| `feature/add-task-screen` | Assignment 1: add task screen, FAB, photos, list polish |

## 🗺️ Roadmap

- [ ] Replace callbacks and `onResume` reloads with **LiveData**
- [x] Add a screen for creating new tasks (with a photo)
- [ ] Store status as an `enum` with a `@TypeConverter`
- [ ] Move the UI to **Fragments**
- [ ] Add a **ViewModel** (MVVM)

## 👤 Author

**Yosef Kh. Saleh**: Software Development student at UCAS

[![GitHub](https://img.shields.io/badge/GitHub-yosef--khaled04-181717?logo=github)](https://github.com/yosef-khaled04)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Yosef%20Saleh-0A66C2?logo=linkedin)](https://www.linkedin.com/in/yosef-saleh-390438280)
[![YouTube](https://img.shields.io/badge/YouTube-@YosefKhSaleh-FF0000?logo=youtube)](https://www.youtube.com/@YosefKhSaleh)
