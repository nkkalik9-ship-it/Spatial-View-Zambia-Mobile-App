# SpatialView Zambia — Android App Architecture & Google AI Studio Guide

This repository contains the **initial-stage native Android foundation** (Kotlin + Jetpack Compose + Material 3) for **SpatialView Zambia**, structured to match Google AI Studio's exact Android compatibility contract.

---

## 1. Why the Previous Git Repo Failed in AI Studio
Google AI Studio's Android runtime requires a **single-module `:app` Gradle 9.3.1 + Kotlin + Jetpack Compose** project with `namespace = "com.example"` and `app/build/outputs/apk/debug/app-debug.apk`. Web/Vite/Capacitor folders (`src/`, `package.json`, `vite.config.ts`) cannot be built by `assembleDebug`.

> **Before pushing to GitHub for AI Studio:** Remove or archive any leftover web template files (`package.json`, `vite.config.ts`, `index.html`, `src/`, `guidelines/`, `postcss.config.mjs`, `pnpm-workspace.yaml`, `default_shadcn_theme.css`) from this folder so only the Android project (`app/`, `gradle/`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `metadata.json`, `.env.example`, `.gitignore`) is tracked on GitHub.

---

## 2. Implemented Initial-Stage Architecture

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # enableEdgeToEdge() + SpatialViewTheme + AppNavHost
├── di/AppContainer.kt               # Constructor DI (OkHttp, Moshi, Retrofit, DataStore)
├── domain/model/ListingModels.kt    # 6 Zambian categories, CurrencyCode (USD/ZMW), TourLink, keyHighlight()
├── data/
│   ├── SampleListingsData.kt        # Bundled offline/fallback listings across all 6 categories
│   ├── local/BookmarksStore.kt      # DataStore Preferences for saved listings
│   ├── remote/
│   │   ├── SupabaseDtos.kt          # Moshi DTOs for properties, tours, enquiries, view RPC
│   │   └── SupabaseApiService.kt    # PostgREST & RPC endpoints
│   └── repository/ListingRepository.kt
└── ui/
    ├── theme/                       # Color.kt (#C4622D), Type.kt, Theme.kt
    ├── components/ListingCard.kt    # Reusable M3 card with Coil + 48dp bookmark target
    ├── navigation/AppNavHost.kt     # Home, Explore, Saved, ListingDetail, TourViewer
    └── screens/
        ├── ExploreViewModel.kt      # MVVM StateFlow<ExploreUiState> (Loading/Success/Error)
        ├── HomeScreen.kt            # Hero, Search, Category Chips, Featured, Destinations
        ├── ExploreScreen.kt         # Search, Category & Province filters
        ├── ListingDetailScreen.kt   # Specs, Amenities, Contact, Enquiry BottomSheet, Tour CTA
        └── TourViewerScreen.kt      # Full-screen WebView for Kuula & R2 Marzipano tours
```

---

## 3. Connecting Your Existing Supabase & Cloudflare R2 Backend
In **Google AI Studio → Secrets**, add:
* `SUPABASE_URL` = your Supabase project URL (`https://...supabase.co`)
* `SUPABASE_ANON_KEY` = your Supabase publishable/anon key
* `R2_PUBLIC_URL` = your Cloudflare R2 public bucket URL (`https://pub-....r2.dev`)

When these secrets are absent, `ListingRepository` automatically serves `SampleListingsData.listings` so the app builds and runs immediately without crashing.

---

## 4. Anti-Hallucination Prompt Rules for Google AI Studio
When asking Google AI Studio to add features (e.g., Private Share `#view/<token>` deep links, multi-unit project master plan view, or category-specific detail cards), include these guardrails:

1. **Do NOT modify build configuration:** Keep `gradle/libs.versions.toml`, `gradle.properties`, `settings.gradle.kts`, `namespace = "com.example"`, `signingConfigs`, and `compileSdk = 37` unchanged.
2. **Use existing layers:** Add new endpoints to `SupabaseApiService.kt`, DTOs to `SupabaseDtos.kt` (with `@JsonClass(generateAdapter = true)`), and business logic to `ListingModels.kt` / `ListingRepository.kt`.
3. **Follow MVVM:** Expose screen state via `StateFlow` + `sealed interface` and collect with `collectAsStateWithLifecycle()`.
4. **No Hilt / No `local.properties` / No Espresso:** Use `AppContainer` constructor DI and local JVM/Robolectric tests (`sdk=36`) only.
