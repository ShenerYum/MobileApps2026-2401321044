# Budgeteer – The Personal Finance Tracker

## 1. Idea

Budgeteer is a modern, offline-first personal finance tracking Android application built with Kotlin, Jetpack Compose, Material 3, Room, and Retrofit. It combines powerful financial tracking with a clean fintech-inspired UI.

---

## 2. Core Features

- **Dashboard**: Real-time overview of current month's remaining budget, budget consumption progress bar (`Budget Spent`), income & expense totals, monthly saved amount, cumulative savings balance, and recent transactions.
- **Transactions Management**: Full CRUD for income and expense transactions with category selection, positive amount enforcement, and a full **Date & Time Picker**.
- **Automatic Monthly Closing & Catch-Up**: Automatically processes and closes missed calendar months on app startup. Idempotently computes surplus/deficit savings transfers and updates closed months when historical transactions are modified.
- **Financial Analytics**: Comprehensive analytics suite featuring multi-period filtering (This Month, Previous Month, Last 3/6 Months, This Year), KPI overview cards, custom Canvas-based **Trend Bar Charts**, **Category Distribution Donut Charts**, and explainable **Category Insights**.
- **Exchange Rate Integration & Currency Support**: Real-time REST exchange rate synchronization via the `Frankfurter (ECB)` API (`https://api.frankfurter.app`) with local Room caching and offline fallback. Supports global display currency switching (`EUR`, `USD`, `GBP`, `JPY`, `CAD`, `AUD`, `CHF`) while preserving canonical EUR base values in SQLite.
- **Categories & Settings**: Manage custom income/expense categories with archiving support and inspect cached cross-currency exchange rates.
- **Custom App Icon**: Modern 3D green/white financial growth app icon.

---

## 3. Architecture & Tech Stack

- **Language**: Kotlin 2.1.10
- **UI Framework**: Jetpack Compose + Material 3
- **Architecture Pattern**: MVVM with Unidirectional Data Flow (UDF) & Coroutines/Flow
- **Local Persistence**: Room Database over SQLite (`exportSchema = true`, KSP)
- **Dependency Injection**: Hilt & AppContainer
- **Networking & REST**: Retrofit 2 + Gson converter
- **Asynchronous Work**: Kotlin Coroutines & StateFlow

---

## 4. User Flow

1. **App Startup**: Automatic monthly catch-up runs to process and close any missed prior months, generating savings transfers sequentially.
2. **Dashboard**: Inspect current month's remaining budget, budget progress, income, expenses, and recent transactions. Tap the budget card to edit the base budget.
3. **Transactions**: Navigate to the Transactions tab to filter by month/type, or tap the `+` Floating Action Button to record a new transaction with date & time selection.
4. **Analytics**: Switch to the Analytics tab to review spending trends, period comparisons, and category distribution charts.
5. **Savings & Categories**: Monitor cumulative savings balance and manage custom income/expense categories.
6. **Settings**: Switch display currency (`USD`, `GBP`, `JPY`, `CAD`, `AUD`, `CHF`, `EUR`) and view/refresh cached exchange rates from the Frankfurter (ECB) REST API.

---

## 5. Navigation & Screen Structure

- **Dashboard**: Main financial summary, budget progress, and quick actions.
- **Transactions**: Filterable transaction lists and add/edit transaction sheet.
- **Analytics**: Financial overview, spending trends, and category distribution charts.
- **Savings**: Accumulated savings balance and monthly transfer history.
- **Categories**: Income and expense category management.
- **Settings**: Display currency selector, exchange rate cache table, and manual rate refresh.

---

## 6. Getting Started

1. Clone the repository.
2. Open the project in Android Studio (Ladybug / Jellyfish or newer).
3. Allow Gradle to synchronize dependencies.
4. Run `./gradlew testDebugUnitTest` to execute the full unit test suite (54/54 tests).
5. Run `./gradlew assembleDebug` or deploy directly to an Android Emulator/device.

---

## 7. APK

Locate the generated APK at:
   `apk/Budgeteer-App.apk`
