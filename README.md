<p align="center">
  <img src="screenshots/logo_booknest_circle.png" width="160" alt="BookNest logo">
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/ic_launcher_eyes.png" width="140" alt="BookNest app icon">
</p>

# BookNest - College Library Book Explorer

An Android app that lets students browse the college library: see which books are available or issued, explore them by category, read the details, reserve a book, and find the library rules and contact details.

**Course:** CDE-315 Mobile Application Development (Mid-Term Lab Practical)
**Name:** Noor-e-Eman
**Roll No:** 113-BSCS/24-361
**Project:** P5 - BookNest

## Features

- Animated splash screen with a 3D flipping book and a quote
- Bottom navigation with three tabs: Books, Categories and Library Info
- 20 books shown as cards with cover, title, author and an Available / Issued label
- 9 categories (tapping one opens only the books of that category)
- Book details screen with edition, ISBN, shelf, status and summary
- Reserve a book (Yes / No dialog, then a notification); issued books show a message instead
- Search Online and Share using implicit intents
- Library rules, timings and librarian details, with Call Librarian and Library Website buttons
- Options menu with Library Rules, About and Exit
- Separate landscape layout for the book details screen; the selected tab and the reserved state survive rotation

## App icon and logo

| Logo | Launcher icon |
|:---:|:---:|
| <img src="screenshots/logo_booknest_circle.png" width="160"> | <img src="screenshots/ic_launcher_eyes.png" width="160"> |

## Screenshots

### Portrait

| Splash | Books | Categories |
|:---:|:---:|:---:|
| <img src="screenshots/splash.jpeg" width="220"> | <img src="screenshots/books.jpeg" width="220"> | <img src="screenshots/categ.jpeg" width="220"> |

| Library Info | About dialog |
|:---:|:---:|
| <img src="screenshots/libinfo.jpeg" width="220"> | <img src="screenshots/about.jpeg" width="220"> |

<!-- Landscape: add detail_landscape.jpeg and categories_landscape.jpeg to the screenshots folder, then remove this comment line and the closing line below
### Landscape

| Book details | Categories |
|:---:|:---:|
| <img src="screenshots/detail_landscape.jpeg" width="380"> | <img src="screenshots/categories_landscape.jpeg" width="380"> |
-->

## Concepts used

| Requirement | Where |
|---|---|
| Explicit intents with `putExtra` | Book card to `BookDetailActivity`, category to `CategoryBooksActivity` |
| Fragments with bottom navigation | `BooksFragment`, `CategoriesFragment`, `LibraryInfoFragment` in `MainActivity` |
| Implicit intents | Search Online, Share, Call Librarian, Library Website |
| Options menu | Library Rules, About, Exit in `BaseActivity` |
| Notification | Channel and `POST_NOTIFICATIONS` permission in `NotificationHelper` |
| Rotation | `layout-land` book details, `onSaveInstanceState` in `MainActivity` and `BookDetailActivity` |
| Resources | Book data in string-arrays, covers in `res/drawable`, no hard-coded text |

## Project structure

```
com.example.booknest
├── activities   Splash, Main, CategoryBooks, BookDetail
├── fragments    Books, Categories, LibraryInfo
├── adapters     BookAdapter, CategoryAdapter
├── models       Book
├── utils        BookRepository, NotificationHelper, IntentHelper
└── views        BookFlipView (custom 3D flipping book)
```

## How to run

1. Clone the repository and open it in Android Studio.
2. Let Gradle sync finish.
3. Run the app on an emulator or a phone (Android 7.0 or newer).

## Note

The ISBNs, library phone number, website and librarian name are sample data.