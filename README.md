# MobileConnect

**MobileConnect** is an Android service and operations console built with Kotlin, Jetpack Compose, Material 3, and Room SQLite. It provides a unified workspace for managing high-volume customer and service records, inspecting and syncing REST API workflows, browsing cross-platform UI coverage, and executing QA validation scenarios.

## Key Features

- **Operations Overview**
  - Executive dashboard with a live operations hero banner, 2×2 KPI bento grid (Customer Records, Open Tickets, REST Workflows, QA Pass Rate), throughput sparkline chart, cross-platform footprint distribution (`Android`, `iOS`, `React Native`, `Flutter`), priority service queue preview, and recent sync audit logs.
  - One-tap **Sync All APIs** action and a **32 Screens** responsive UI inventory sheet.
- **Records Directory (15,000+ Indexed SQLite Records)**
  - Fast paginated directory backed by Room SQLite with WAL journaling and indexed columns (`recordCode`, `status`, `platform`, `tier`, `region`, `fullName`, `organization`).
  - Dual-mode segmented view for **Customers** (15,000 pre-seeded records) and **Service Tickets** (48 pre-seeded tickets).
  - Instant search, status/platform filtering, incremental **Load 40 more** pagination, full CRUD dialogs/sheets, status transitions, and linked ticket creation.
- **REST API Workflows (24 Endpoints)**
  - Filterable registry of 24 Java-backed REST API endpoints grouped across *Customer Sync*, *Ticket Ops*, *Telemetry*, *Auth & RBAC*, *SLA Engine*, and *Audit*.
  - Color-coded HTTP method badges (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`), health/latency summary bar, JSON payload/response inspector sheet, single-endpoint test execution, and full batch sync with live progress and persistent audit logs.
- **Cross-Platform QA Suite (88 Scenarios)**
  - Validation workbench covering *Performance*, *API Integration*, *Reliability*, *UI Responsiveness*, and *Data Sync* across `Android`, `iOS`, `React Native`, and `Flutter`.
  - Animated pass-rate ring chart, category/platform filters, single-scenario diagnostic sheet, and full-suite runner with live progress updates persisted to Room.
- **Adaptive & Accessible UI**
  - Edge-to-edge layout (`enableEdgeToEdge`) with safe-area and navigation bar inset handling.
  - Responsive navigation shell: bottom `NavigationBar` on compact phones and side `NavigationRail` on foldables/tablets (`≥ 600dp`).
  - Light and Dark theme switcher plus vault reset option inside the operator profile sheet.
  - Custom adaptive launcher icon and locally bundled Google Fonts (**Plus Jakarta Sans**, **Inter**, and **JetBrains Mono**).

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin |
| UI Framework | Jetpack Compose + Material 3 |
| Architecture | MVVM (`AndroidViewModel` + `StateFlow` / `collectAsStateWithLifecycle`) + Repository pattern |
| Local Persistence | Room (SQLite with WAL mode) + KSP |
| Concurrency | Kotlin Coroutines & Flow |
| Image Loading | Coil (`AsyncImage`) |
| Typography | Bundled static `.ttf` fonts (`Plus Jakarta Sans`, `Inter`, `JetBrains Mono`) |
| Build System | Gradle (Kotlin DSL) with Version Catalog (`gradle/libs.versions.toml`) |

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge shell, adaptive nav, seeding overlay, sheets/dialogs
├── data/
│   ├── Entities.kt                  # Room entities & lightweight projection models
│   ├── Daos.kt                      # Indexed reactive DAOs & paginated SQL queries
│   ├── MobileConnectDatabase.kt     # WAL-enabled Room database singleton
│   ├── DatabaseSeeder.kt            # Deterministic batch seeder (15,000 customers, 48 tickets, 24 APIs, 88 QA scenarios)
│   └── OperationsRepository.kt      # Data access, CRUD, simulated API sync & QA suite runner
└── ui/
    ├── MobileConnectViewModel.kt    # UI state, filters, pagination & async workflow orchestration
    ├── components/
    │   └── SharedComponents.kt      # OpsCard, StatusPill, HttpMethodBadge, KPI cards & Canvas charts
    ├── screens/
    │   ├── OverviewScreen.kt        # Operations dashboard
    │   ├── RecordsScreen.kt         # Paginated Customers & Tickets directory
    │   ├── ApisScreen.kt            # 24 REST API workflows console
    │   ├── QaSuiteScreen.kt         # 88 cross-platform validation scenarios
    │   └── SheetsAndDialogs.kt      # Detail/editor sheets, create dialogs, 32-screen catalog & profile
    └── theme/
        ├── Color.kt                 # Light/Dark palette & semantic OpsColors
        ├── Theme.kt                 # Material 3 theme & shapes
        └── Type.kt                  # Typography scale with bundled fonts
```

## Build & Run

- **Minimum SDK:** 24 (`Android 7.0`)
- **Target / Compile SDK:** 37
- **Application ID:** `com.aistudio.mobileconnect.qrxvkt`

Build a debug APK from the project root using Gradle:

```bash
./gradlew :app:assembleDebug
```

Run local unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

On first launch, MobileConnect automatically seeds the local SQLite database inside a single background transaction and displays a progress overlay until all records are indexed. You can re-seed or reset the database anytime from the operator profile sheet (**Reset Vault**).
