<p align="center">
  <img src="app/src/main/res/drawable/spedwise_logo.png" alt="SpendWise Logo" width="120" />
</p>

<h1 align="center">SpendWise</h1>

<p align="center">
  <b>A modern personal finance tracker built with Jetpack Compose & Material 3</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?logo=android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-purple?logo=kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose-blue?logo=jetpackcompose" />
  <img src="https://img.shields.io/badge/Min_SDK-24-orange" />
  <img src="https://img.shields.io/badge/Target_SDK-36-brightgreen" />
  <img src="https://img.shields.io/badge/Version-1.0-informational" />
</p>

---

## 📖 Overview

**SpendWise** is a clean, offline-first Android application for tracking personal income and expenses. It provides real-time balance tracking, smart spending insights, interactive charts, savings goal management, and a beautiful dark/light theme — all without requiring an internet connection or any account sign-up.

---

## ✨ Features

### 🏠 Dashboard (Home Screen)
- **Balance overview** — see your current balance, total income, and total expenses at a glance.
- **Smart Insights** — automated, AI-style spending analysis that compares daily and weekly spending to averages, flagging over-spending or celebrating savings.
- **Spending Breakdown** — animated donut chart with category legend showing where your money goes.
- **Weekly Spending** — bar chart visualizing daily spending patterns over the past week.
- **Recent Transactions** — quick access to the latest entries with one-tap navigation to the full list.

### 💸 Transaction Management
- **Add / Edit / Delete** transactions with amount, type (Income or Expense), category, date, and optional notes.
- **10 built-in categories** — Food & Dining 🍔, Transport 🚗, Shopping 🛍️, Bills & Utilities 📄, Entertainment 🎬, Health 💊, Education 📚, Salary 💰, Investment 📈, Other 📌.
- **Search** transactions by notes, category, or type.
- **Filter chips** — quickly filter by Income, Expense, or any specific category.

### 📊 Insights Screen
- **Top spending category** and **monthly expense total** summary cards.
- **Weekly comparison** — this week vs. last week with percentage change indicator.
- **Category breakdown** — donut chart and legend for the current month.
- **Daily spending trend** — per-day breakdown for the current month.

### 🎯 Savings Goals
- **Create, edit, and delete** savings goals with target amount, current saved amount, month, and year.
- **Progress tracking** — visual progress card showing how close you are to each goal.

### 🌗 Dark / Light Mode
- Toggle between dark and light themes instantly via the header icon on the home screen.
- Custom curated color palettes for both modes — deep dark tones and clean light surfaces.

### 💰 Currency
- All amounts formatted in **Indian Rupees (₹)** using locale-aware formatting.

---

## 🏗️ Architecture

SpendWise follows the **MVVM (Model-View-ViewModel)** architecture pattern with a clean separation of concerns:

```
com.example.spendwise
├── data
│   ├── local          # Room Database, DAOs
│   ├── model          # Entity classes (Transaction, SavingsGoal)
│   └── repository     # Repository pattern for data access
├── navigation         # Navigation graph & bottom nav bar
├── ui
│   ├── components     # Reusable Compose components (charts, cards)
│   ├── screens        # Screen-level composables
│   └── theme          # Color palette, typography, theme manager
├── utils              # Category definitions, currency/date helpers, spend analyzer
├── viewmodel          # ViewModels for each screen
└── MainActivity.kt    # Single-activity entry point
```

### Data Flow

```
Room DB ──▶ DAO ──▶ Repository ──▶ ViewModel ──▶ Compose UI
                                        ▲
                                        │
                                  User Actions
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 1.9 |
| **UI Framework** | Jetpack Compose with Material 3 |
| **Navigation** | Navigation Compose 2.7.6 |
| **Database** | Room 2.6.1 (SQLite) |
| **Annotation Processing** | KSP 1.9.0 |
| **Async** | Kotlin Coroutines + Flow |
| **State Management** | ViewModel + `collectAsState()` |
| **Build System** | Gradle with Kotlin DSL |
| **Android Gradle Plugin** | 8.2.0 |
| **Min SDK** | 24 (Android 7.0 Nougat) |
| **Target SDK** | 36 |

---

## 📦 Dependencies

```kotlin
// Core
androidx.core:core-ktx:1.12.0
androidx.lifecycle:lifecycle-runtime-ktx:2.6.2
androidx.activity:activity-compose:1.8.2

// Compose (BOM 2023.08.00)
androidx.compose.ui:ui
androidx.compose.material3:material3
androidx.compose.material:material-icons-extended

// Navigation
androidx.navigation:navigation-compose:2.7.6

// ViewModel
androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2
androidx.lifecycle:lifecycle-runtime-compose:2.6.2

// Room
androidx.room:room-runtime:2.6.1
androidx.room:room-ktx:2.6.1

// Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK 8** or higher
- **Android SDK** with API level 36 installed

### Build & Run

1. **Clone** the repository:
   ```bash
   git clone https://github.com/<your-username>/SpendWise.git
   cd SpendWise
   ```

2. **Open** the project in Android Studio.

3. **Sync** Gradle when prompted.

4. **Run** the app on an emulator or physical device (API 24+):
   ```bash
   ./gradlew installDebug
   ```

---

## 📁 Project Structure

```
SpendWise/
├── app/
│   ├── build.gradle.kts          # App-level build config
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/spendwise/
│       │   ├── MainActivity.kt
│       │   ├── data/              # Database layer
│       │   ├── navigation/        # Nav graph + bottom bar
│       │   ├── ui/                # Screens, components, theme
│       │   ├── utils/             # Helpers & analyzers
│       │   └── viewmodel/         # Screen ViewModels
│       └── res/                   # Drawables, mipmaps, values
├── build.gradle.kts               # Root build file
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

## 🎨 Design

- **Color Palette** — Teal/Emerald primary (`#00B894`), Warm Amber secondary (`#FF9F43`), finance-specific green/red for income/expense.
- **Typography** — Material 3 default type scale.
- **Charts** — Custom Canvas-drawn animated donut chart and weekly bar chart — no third-party charting library needed.
- **Components** — Reusable `TransactionCard`, `InsightCard`, `GoalProgressCard`, `EmptyState`, `DonutChart`, `WeeklyBarChart`, and `CategoryLegend`.

---

## 🗄️ Database Schema

### `transactions` table

| Column | Type | Description |
|---|---|---|
| `id` | `Long` (PK, auto) | Unique identifier |
| `amount` | `Double` | Transaction amount |
| `type` | `String` | `"Income"` or `"Expense"` |
| `category` | `String` | Category display name |
| `date` | `Long` | Timestamp in milliseconds |
| `notes` | `String` | Optional description |

### `savings_goals` table

| Column | Type | Description |
|---|---|---|
| `id` | `Long` (PK, auto) | Unique identifier |
| `name` | `String` | Goal name |
| `targetAmount` | `Double` | Target savings amount |
| `currentAmount` | `Double` | Amount saved so far |
| `month` | `Int` | Goal month (1–12) |
| `year` | `Int` | Goal year |

---

## 📄 License

This project is open source. Feel free to fork, modify, and use it for your personal or educational purposes.

---

<p align="center">
  Made with ❤️ using Kotlin & Jetpack Compose
</p>
