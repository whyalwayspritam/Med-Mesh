# MedMesh — Hyperlocal Community Health & Medicine Mesh

**Created By Pritam Jana 12 A**

MedMesh is a native Android application built with **Kotlin**, **Jetpack Compose (Material Design 3)**, **Firebase (Auth, Firestore, App Check, Firebase AI Logic)**, and **Groq Cloud AI** that unifies patients, senior citizens, local pharmacies, and platform administrators on a single real-time community health mesh.

> 📊 **Complete 40-Slide Feature Presentation Included:** [`public/MedMesh_Complete_40_Slides.pptx`](public/MedMesh_Complete_40_Slides.pptx) — visual walkthrough covering every screen, AI pipeline, chart, and workflow.

---

## Table of Contents

1. [Core Value Proposition](#core-value-proposition)
2. [Role Portals & Complete Feature Breakdown](#role-portals--complete-feature-breakdown)
   - [1. Patient Portal (4 Adaptive Tabs)](#1-patient-portal-4-adaptive-tabs)
   - [2. Elder Care Mode (72dp Voice-First Accessibility)](#2-elder-care-mode-72dp-voice-first-accessibility)
   - [3. Chemist B2B Portal (4 Pharmacy Sub-Tabs)](#3-chemist-b2b-portal-4-pharmacy-sub-tabs)
   - [4. Administrator Command Console](#4-administrator-command-console)
3. [Hybrid 5-Model AI Architecture & Zero-PII Privacy](#hybrid-5-model-ai-architecture--zero-pii-privacy)
4. [Authentication, RBAC & Firestore Cloud Schema](#authentication-rbac--firestore-cloud-schema)
5. [UI/UX & Adaptive Design System](#uiux--adaptive-design-system)
6. [Project Structure](#project-structure)
7. [Tech Stack & Key Dependencies](#tech-stack--key-dependencies)
8. [Permissions](#permissions)
9. [Setup, Secrets & GitHub Actions APK Build](#setup-secrets--github-actions-apk-build)

---

## Core Value Proposition

| Pillar | What MedMesh Solves | Key Capability |
| :--- | :--- | :--- |
| **Affordability** | Branded medicines often cost 3×–9× more than identical chemical salts | **Generic Price-Gap X-Ray** compares Brand MRP vs. Top IP Generic vs. **Jan Aushadhi** (71%–89% savings/tablet) with annual ₹ calculator & Doctor Switch cards |
| **Emergency Availability** | Midnight pharmacy hunting without stock certainty | **5 km SOS Stock-Ping Radar** with `24x7` & `2–8°C Cold-Chain` filters, **30-minute stock locks**, and **2-stop EV Smart Cart split** |
| **Clinical Safety** | Hidden duplicate salts, jargon-heavy lab PDFs & herb-drug clashes | **4-Layer Clinical Guardrails**, **AI Lab Report Translator**, **CDSCO Batch Recall Guard**, and **Ayurveda + Allopathy Safety Matrix** |
| **Senior Accessibility** | Small English strip labels & missed doses | **72dp High-Contrast Elder Care Mode** with native **Text-to-Speech (EN / HI / GU / MR)**, Sun & Moon pill shapes, and **1-tap 108 SOS** |
| **Pharmacy Economics** | Expiring shelf inventory & paper compliance logs | **Chemist B2B Dead-Stock Swaps (38%–48% off)**, **Monthly Reverse Bidding**, **Seasonal Demand AI**, and **Schedule H/H1 + B2B Khata** |

---

## Role Portals & Complete Feature Breakdown

MedMesh dynamically adapts its theme, navigation chrome, and permissions across **4 Role Modes** (`AppRole`: `PATIENT`, `ELDER_CARE`, `CHEMIST_B2B`, `ADMIN`), switchable from the scrollable top header bar (respecting real-time Admin feature flags).

### 1. Patient Portal (4 Adaptive Tabs)

#### A. Command Center (`PatientCommandScreen.kt`)
- **Admin Broadcast Banner**: Displays live global alerts pushed from the Admin Console (`/appConfig/global`).
- **Hero Mesh Banner**: Live status indicator (`5 CHEMISTS ACTIVE • 30M LOCK READY`).
- **Admin Console Shortcut Card**: Shown to administrators for 1-tap jump to User Management (`ADMIN CONSOLE • ADD & MANAGE USERS`).
- **4 Quick-Action Hero Tiles**:
  - `Scan Strip / Rx` — Launches Gemini Vision & Price X-Ray scanner.
  - `5 km SOS Ping` — Opens live neighborhood radar mesh.
  - `Voice Ask (Groq)` — Opens hands-free voice & text Q&A sheet (`Whisper + gpt-oss-20b`).
  - `Care Mode` — Switches into 72dp Voice-First Elder Care UI.
- **Live Neighborhood Outbreak Radar**: Anonymized pin-code alerts (e.g., *PIN 400050 Dengue platelet-care demand +28%*, *AQI 178 Inhaler Guard*, *Free Thalassemia & Flu Vax Camp with ABHA QR check-in*).
- **Instant Generic X-Ray Presets**: 1-tap cards for *Dolo 650 (71% off)*, *Pan-D PR (83% off)*, *Augmentin 625 (72% off)*, and *Telma 40 (89% off)*.
- **Active Interaction Guard Profile**: Displays active daily pills with direct **`Add Medicine`** and **`1-Page Prep`** buttons, plus the `Created By Pritam Jana 12 A` footer card.

#### B. AI X-Ray & Lab Report Translator (`PatientScannerScreen.kt`)
- **Zero-Permission Strip Scanner**: Uses Android Photo Picker (`ActivityResultContracts.PickVisualMedia`) + `gemini-3.8-flash` to identify strips/prescriptions without requesting broad storage permissions.
- **Custom Medicine Search & Preset Analysis**: Side-by-side Brand MRP vs. Top IP Generic vs. Jan Aushadhi `/tablet` breakdown, interactive **monthly tablet slider (5–90 tabs)**, and annual `₹` savings calculator.
- **4-Language Plain Explanations**: Instant switching across **English**, **Hindi (`हिन्दी`)**, **Gujarati (`ગુજરાતી`)**, and **Marathi (`मराठी`)**.
- **4-Layer Clinical Safety Guardrails**:
  1. **Duplicate Salt Alert** (checks against user's active daily pills, e.g., Telmisartan conflict).
  2. **Drug-Food & Alcohol Clash** rules (meal timing, potassium/alcohol warnings).
  3. **Pregnancy & Lactation Warnings** (e.g., Telmisartan FDA contraindication).
  4. **Pediatric Weight Rules** (prevents adult tablet misuse under 40 kg).
- **Doctor Switch Card**: Copyable/shareable message asking a doctor to approve switching to an identical IP generic.
- **Scan-to-Schedule Bridge**: **`Add Scanned Medicine`** pre-fills `AddMedicineDialog` with scanned brand & salt directly into Vault & Daily Guard.
- **AI Lab Report Translator**: Parses multi-line Metabolic & CBC panels (`HbA1c`, `Fasting Glucose`, `Hemoglobin`, `LDL Cholesterol`, `TSH`, `Serum Creatinine`) into `NORMAL` / `HIGH` / `LOW` / `CRITICAL` chips, plain-English notes, and an actionable 3-step checklist.

#### C. 5 km Hyperlocal Mesh (`PatientMeshScreen.kt`)
- **Live `RadarPulseCanvas`**: Custom Jetpack Compose Canvas drawing concentric 5 km rings and interactive pharmacy nodes (`0.8 km` to `4.4 km`).
- **SOS Stock-Ping Broadcast**: Search urgent meds (e.g., *Insulin Glargine*, *Portable O2*) with instant filter chips for **`24x7 Night Pharmacy`** and **`Cold-Chain 2–8°C`**.
- **30-Minute Inventory Lock**: Reserve verified stock at any responding chemist with a live countdown lock.
- **Smart 2-Stop Cart Split**: Automatically pairs Jan Aushadhi generics (Stop 1) + Cold-Chain specialty insulin (Stop 2) under a single EV MedRider dispatch with **4-digit delivery OTP** and **Discreet Packaging** toggle.
- **Monthly Chronic Reverse-Bidding & GST Invoices**: Compares competing pharmacy monthly quotes (up to **34% off**, **3-month price locks**, and itemized **GST Invoice dialog**).

#### D. Home Cabinet & Health Vault (`PatientVaultScreen.kt`)
- **Personal Cabinet & Expiry Guard**: Tracks remaining tablets (`9/15`), color-coded expiry countdowns (`<=30 days` Clinical Amber alert), and storage humidity/temperature rules.
- **Add / Delete Custom Medicines (`AddMedicineDialog.kt`)**: Cloud-synced via `MedicineRepository` to `/users/{uid}/medicines/{medId}`, dynamically updating Home Cabinet, Active Interaction Guard Profile, and Elder Sun & Moon Schedule.
- **CDSCO Batch Recall Guard**: Flags active batch safety recalls (e.g., *CDSCO BATCH ALERT #MH-2026-884 on KofFree Cough Syrup*).
- **1-Tap NGO Medicine Donation**: Schedules charitable pickup via *Uday MedBank* for eligible unopened strips.
- **Chronic Vitals Tracker**: Live logging for **Blood Pressure (`mmHg`)**, **Fasting Sugar (`mg/dL`)**, **Inhaler Puffs**, and **Thyroid Fast Timer**.
- **Ayurveda Herb-Drug Interaction Engine**: Cross-checks *Turmeric/Curcumin* (`DANGER` bleeding risk with Aspirin), *Ashwagandha* (`CAUTION`), *Giloy* (`CAUTION`), and *Triphala* (`SAFE` with 2-hr gap) against active allopathic meds.
- **Care Utilities**: Modal sheets for **1-Page Doctor Visit Prep**, **Emergency ICE Card**, **Pharmacist Chat**, **Home Lab Booking**, and **ABHA Health ID Sync**.

---

### 2. Elder Care Mode (`ElderCareScreen.kt`)

Designed specifically for senior citizens and low-vision users:
- **72dp High-Contrast UI**: Automatic `MedMeshTheme(elderCareMode = true)` scaling with high-visibility **Elder Gold (`#FACC15`)** borders and large touch targets.
- **4-Language Voice Selector**: Instant oversized pills for **English**, **हिन्दी**, **ગુજરાતી**, and **मराठी**.
- **4 Giant Action Tiles**:
  1. **Point & Speak Strip Reader**: Uses native Android **`TextToSpeech`** (`en-IN`, `hi-IN`, `gu-IN`, `mr-IN`) to read medication instructions and low-stock alerts aloud.
  2. **Visual Sun-and-Moon Pill Chart**: `Morning`, `Afternoon`, `Evening`, `Night` slots displaying **tablet color & physical shape** (`Oval`, `Round`, `Half-Tab`, `Capsule`) with 1-tap `Taken` marking.
  3. **Family Caregiver & Split-Bill Wallet**: Shows live caregiver sync (*Aarav & Priya*), missed-dose escalation status, shared family wallet balance (`₹2,450`), and **1-tap Low-Stock Auto-Refill**.
  4. **One-Tap 108 Emergency SOS**: Direct `Intent.ACTION_DIAL` (`tel:108`) emergency dialer tile.
- **Direct `+ Add Medicine to Schedule`** button inside Elder Care.

---

### 3. Chemist B2B Portal (`ChemistB2BScreen.kt`)

Transforms local pharmacies into connected smart mesh nodes across 4 sub-tabs:
1. **SOS Queue**: Displays anonymized patient SOS tokens (`#MM-492`), distance, cold-chain gel pack indicators, and **`Confirm Stock & Lock 30m`** with live countdown timer (`30:00`).
2. **Dead-Stock B2B Marketplace**: Publish short-expiry (3–6 months left) surplus stock or claim neighboring pharmacy lots at **38%–48% wholesale discount** on B2B Khata.
3. **Bids & Seasonal Demand AI**: Respond to patient monthly reverse-bid baskets, monitor pin-code seasonal spike forecasts (*+34% Viral/ORS*, *+22% Inhalers*), and query the **B2B Counter Copilot (`gpt-oss-120b`)**.
4. **Schedule H / H1 Ledger & B2B Khata**: Digital Rx compliance registry (Schedule tag, medicine, Dr. & Rx serial code, timestamp) alongside live **B2B Khata settlement tracker (`₹18,450`)**.

---

### 4. Administrator Command Console (`AdminConsoleScreen.kt`)

Full zero-trust platform governance across 3 sub-tabs:
1. **Users & Roles**: Live KPI counters (`Total Users`, `Admins`, `Suspended`), real-time search, **`Add User`** creation dialog (`Name`, `Email`, `Role: USER/ADMIN`, `Account Mode`), `Promote/Demote Admin` toggle, `Suspend/Activate`, and `Delete` (with self-protection guard).
2. **Admin Refs**: Generate or define custom `MEDMESH-ADMIN-...` login reference codes, copy to clipboard, toggle active/revoked status, and delete codes.
3. **App Control**: Real-time `/appConfig/global` switches for **Maintenance Mode**, **New Registrations**, **Groq AI**, **Gemini Vision**, **Elder Care Mode**, **Chemist B2B Mode**, plus **Global Broadcast Banner** and **Outbreak Radar Text**.

---

## Hybrid 5-Model AI Architecture & Zero-PII Privacy

Orchestrated by `HybridAiRepository.kt`, `GroqApiService.kt`, `GeminiVisionService.kt`, and `PiiScrubber.kt`:

| Model / Engine | Provider | Role in MedMesh | Latency / Behavior |
| :--- | :--- | :--- | :--- |
| **`openai/gpt-oss-20b`** | Groq | Fast 4-language plain summaries & Voice Ask clinical answers | ~138 ms ultra-low latency |
| **`openai/gpt-oss-120b`** | Groq | Deep generic price X-ray, drug-food-alcohol interactions, lab reasoning & B2B Counter AI | Structured JSON pharmacology |
| **`openai/gpt-oss-safeguard-20b`** | Groq | Safety guardrail auditing queries against self-medication risks | Appends `SAFE`/`CAUTION` check |
| **`whisper-large-v3-turbo`** | Groq Audio | Transcribes `.m4a` AAC voice recordings from `VoiceRecorderHelper.kt` | Multilingual Indian accent STT |
| **`gemini-3.8-flash`** | Firebase AI Logic | Multimodal blister strip photo & lab report OCR / analysis | Vision + structured breakdown |
| **Local Clinical Cache + Fallback** | On-Device | Instant 24 ms lookup for presets + graceful offline clinical fallback if `GROQ_API_KEY` is unset | 100% resilient UX |

- **On-Device Zero-PII Privacy (`PiiScrubber.kt`)**: Automatically scrubs Aadhaar numbers, PAN IDs, 10-digit Indian phone numbers, email addresses, and dates of birth into `[REDACTED]` before external LLM calls, reporting live redaction counts in `ApiStatusBottomSheet`.
- **Direct Header Logout & Telemetry**: Persistent `MedMeshTopHeader` shows live `Zero-PII`, `AI <latency>ms` telemetry pill (opens `ApiStatusBottomSheet`), scrollable role switcher, and a direct **`Logout`** button with confirmation dialog.

---

## Authentication, RBAC & Firestore Cloud Schema

- **Google-Only Credential Manager (`AuthScreen.kt`)**:
  - Uses Jetpack `CredentialManager` (`GetGoogleIdOption` silent auto sign-in + `GetSignInWithGoogleOption` account picker) exchanged via `GoogleAuthProvider`. No anonymous login is used.
  - Supports **3 Login Modes**: *User Sign In*, *Create Account* (with Patient / Elder Care / Chemist B2B preference), and *Admin Login* (validated against `/adminReferences/{code}`).
  - Built-in **SHA-1 Diagnostic** helper displays active APK signing certificate fingerprint on OAuth configuration errors.
  - Real-time **Suspension & Maintenance Gates** (`StatusGateScreen` in `MainActivity.kt`).
- **Zero-Trust Firestore Collections (`firebase-blueprint.json` & `firestore.rules`)**:
  - `/users/{userId}` — Profile, RBAC role (`USER` / `ADMIN`), `accountMode`, `status` (`ACTIVE` / `SUSPENDED`).
  - `/users/{userId}/medicines/{medId}` — User-authored medicine cabinet & daily schedule entries.
  - `/admins/{adminId}` — Authoritative administrator privilege markers.
  - `/adminReferences/{refId}` — Admin invitation & login reference codes.
  - `/appConfig/{configId}` — Global feature flags & broadcast announcements.
- **Firebase App Check (`AppCheckHelper.kt`)**: Configured on launch before UI/ViewModels initialize.

---

## UI/UX & Adaptive Design System

- **Dark-Clinical Palette (`Theme.kt`)**:
  - `ObsidianCanvas` (`#090D16`), `ElevatedSurface` (`#111827`), `BioluminescentEmerald` (`#10B981`), `ElectricCyan` (`#06B6D4`), `ElderGold` (`#FACC15`), `ClinicalAmber` (`#F59E0B`), `CrimsonCoral` (`#F43F5E`).
- **Adaptive Form Factors**: Uses `BoxWithConstraints` (`maxWidth >= 700.dp`) to switch automatically between bottom `NavigationBar` (phones) and side `NavigationRail` (tablets/foldables).
- **Tabular Numbers**: `TabularNumberStyle` (`tnum`) keeps prices, countdown timers, and lat/distance metrics aligned.
- **Edge-to-Edge**: Transparent dark system bars via `enableEdgeToEdge()` with safe `WindowInsets` handling and `BackHandler` across secondary roles/tabs.

---

## Project Structure

```text
├── .github/workflows/build-apk.yml          # GitHub Actions CI/CD Debug APK + SHA printer
├── app/src/main/java/com/example/
│   ├── MainActivity.kt                      # Auth gate, adaptive Scaffold, Logout & dialogs
│   ├── ai/
│   │   ├── AppCheckHelper.kt                # Firebase App Check initialization
│   │   ├── GeminiVisionService.kt           # Firebase AI Logic (gemini-3.8-flash)
│   │   ├── GroqApiService.kt                # Retrofit/OkHttp Groq LLM & Whisper client
│   │   ├── HybridAiRepository.kt            # 3-tier routing, telemetry & caching
│   │   ├── PiiScrubber.kt                   # On-device regex PII redaction
│   │   └── VoiceRecorderHelper.kt           # AAC/M4A MediaRecorder helper
│   ├── data/
│   │   ├── AdminRepository.kt               # Firestore Users, AdminRefs & AppConfig
│   │   ├── MedicineRepository.kt            # Firestore /users/{uid}/medicines CRUD
│   │   ├── FirestoreErrorHandler.kt         # Safe Firestore exception mapping
│   │   └── MedMeshSeedData.kt               # Seeded Indian clinical datasets & pricing
│   ├── model/
│   │   ├── MedMeshModels.kt                 # Domain models, enums & ApiTelemetry
│   │   └── AuthAdminModels.kt               # UserProfile, AdminReference, AppConfig
│   ├── ui/
│   │   ├── components/                      # Header, GlassCard, RadarPulseCanvas, AddMedicineDialog, Sheets
│   │   ├── screens/                         # Auth, Patient (4), ElderCare, ChemistB2B, AdminConsole
│   │   └── theme/                           # Color, Typography, Theme (Dark + Elder Care)
│   └── viewmodel/
│       └── MedMeshViewModel.kt              # StateFlow orchestration & CRUD actions
├── public/MedMesh_Complete_40_Slides.pptx   # 40-slide illustrated feature presentation
├── firebase-blueprint.json                  # Firestore entity & collection schema
├── firestore.rules                          # Zero-trust Firestore security rules
├── firestore.test.js                        # Security rules emulator tests
└── .env.example                             # Secrets placeholder (GROQ_API_KEY)
```

---

## Tech Stack & Key Dependencies

- **Language & UI**: Kotlin, Jetpack Compose BOM, Material 3, Material Icons Extended, `activity-compose`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`, Coil (`coil-compose`)
- **Networking & Serialization**: Retrofit, OkHttp + Logging Interceptor, Moshi + KSP Codegen, Kotlin Coroutines
- **Backend & Security**: Firebase BOM (`firebase-auth`, `firebase-firestore`, `firebase-ai`, `firebase-appcheck-debug`, `firebase-appcheck-recaptcha`), Jetpack Credential Manager (`androidx-credentials`, `androidx-credentials-play-services`, `googleid`)
- **Build & Tooling**: Android Gradle Plugin (Compile/Target SDK 36, Min SDK 24, Java 11), Gradle 9.3.1, Secrets Gradle Plugin, Robolectric + JUnit4 tests

---

## Permissions

Declared in `app/src/main/AndroidManifest.xml` following least-privilege Google Play guidelines:
- `android.permission.INTERNET` & `android.permission.ACCESS_NETWORK_STATE` — Cloud AI, Firebase Auth & Firestore sync.
- `android.permission.RECORD_AUDIO` — Requested at runtime via Compose permission launcher only when recording voice queries in **Voice Ask (Groq)**.
- *Zero storage permissions required*: Image/strip selection uses Android's zero-permission Photo Picker (`PickVisualMedia`).

---

## Setup, Secrets & GitHub Actions APK Build

### 1. Local / AI Studio Configuration
1. **Firebase Configuration**: Ensure `app/google-services.json` is linked to your Firebase project with **Google Sign-In**, **Cloud Firestore** (`firestore.rules` deployed), and **Firebase AI Logic** enabled.
2. **Optional Groq API Key**: Add `GROQ_API_KEY=<your_key>` in AI Studio **Secrets** (or local `.env` — never committed to Git). Without a key, MedMesh gracefully runs with clinical offline fallback data.
3. **Google Auth Platform**: Add your SHA-1 / SHA-256 fingerprint in **Firebase Console → Project Settings → Your Apps** and register your test user email under **Google Cloud Console → Google Auth Platform → Audience** if publishing status is *Testing*.

### 2. Automated GitHub Actions Debug APK (`.github/workflows/build-apk.yml`)
Every push to `main` / `master` (or manual `workflow_dispatch`) automatically builds a signed `app-debug.apk` artifact (`MedMesh-Debug-APK`):
- Restores `app/google-services.json` (directly from repo or `GOOGLE_SERVICES_JSON` repository secret).
- Restores `debug.keystore` from `debug.keystore.base64` / `DEBUG_KEYSTORE_BASE64` secret or cached GitHub fallback keystore, and prints the exact **SHA-1 & SHA-256** fingerprints in the **GitHub Actions Step Summary**.
- Builds `:app:assembleDebug` on JDK 17 + Gradle 9.3.1 and uploads `app/build/outputs/apk/debug/app-debug.apk`.
