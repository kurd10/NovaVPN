# NovaVPN

NovaVPN is a consumer VPN app for Android, built with Kotlin and Jetpack Compose.
This repository contains the **Technical Foundation v1** build: the Android app,
the Firebase backend workspace, the admin dashboard front-end shell and the
project documentation.

> **Honest status:** this is not yet a working VPN. No VPN provider or engine is
> integrated, so the app never claims to protect traffic. The provider, billing and
> device-enforcement boundaries use explicit "not configured" implementations
> instead of mock data. See [What is not included yet](#what-is-not-included-yet).

---

## Table of contents

- [Screenshots](#screenshots)
- [Features](#features)
- [What is not included yet](#what-is-not-included-yet)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Getting started](#getting-started)
  - [Requirements](#requirements)
  - [Build and run](#build-and-run)
  - [Tests](#tests)
- [Project structure](#project-structure)
- [Build variants](#build-variants)
- [Documentation](#documentation)
- [Admin dashboard](#admin-dashboard)
- [Firebase backend](#firebase-backend)
- [Roadmap](#roadmap)
- [Privacy and security notes](#privacy-and-security-notes)
- [Third-party components](#third-party-components)

---

## Screenshots

| Home | Locations | Premium |
|---|---|---|
| ![Home](docs/screenshots/home.png) | ![Locations](docs/screenshots/locations.png) | ![Premium](docs/screenshots/premium.png) |

---

## Features

Implemented in the current build:

- **Material 3 UI** with light/dark themes and persisted theme preference.
- **Bottom navigation** across Home, Locations, Premium, Profile and Settings,
  plus Support, Authentication, Devices, Split tunneling, Notifications,
  Language, Privacy and About routes.
- **In-app localization** with runtime locale switching, RTL support for Arabic,
  and draft English, Arabic and Kurdish Sorani (`ckb`) string resources.
- **Provider-independent VPN layer** with a `VpnProvider` interface, a connection
  state machine, error mapping and an opt-in auto-reconnect policy
  (`VpnConnectionManager`), unit-tested.
- **Honest unconfigured provider** (`UnconfiguredVpnProvider`): no server catalog,
  no connection claims, and simulated sessions are always flagged as demo.
- **Firebase Authentication**: email/password and Google sign-in (Credential
  Manager), with a Firestore-backed public user profile.
- **Server selection logic**: search, filtering, eligibility rules and automatic
  selection - ready for a real catalog, currently showing an empty state.
- **Split tunneling UI** with mutually exclusive include/exclude modes, persisted
  locally (not enforced until the VPN engine exists).
- **Settings** persisted in a single Preferences DataStore: theme, language,
  notifications by category, auto-reconnect, selected server.
- **Detail screens** for device information, support/troubleshooting, privacy
  summary and about.
- **Loading / empty / error / offline states** across screens.
- **Firestore security rules** (default deny) and the Firebase project wiring.
- **Admin dashboard front-end shell** with all modules as empty states.
- **Tests**: JVM unit tests for domain rules, connection manager, preferences
  mapping, formatters and validation, plus instrumented Compose tests for
  navigation, RTL direction, theme persistence and not-configured disclosures.

---

## What is not included yet

The following are deliberately absent and are not claimed anywhere in the app:

- Real VPN connections or traffic protection of any kind.
- Android `VpnService` integration and the VPN permission flow (blocked on
  provider selection).
- A server catalog, latency/load measurements or provider SDK.
- Google Play Billing, real subscription entitlements or prices.
- Backend-enforced one-device policy, device transfer or account deletion.
- FCM push delivery, Crashlytics, Analytics and Remote Config.
- A production admin backend (the dashboard is a static front-end shell).
- A system-level kill switch (the in-app text is informational only).
- An iOS app (planning document only).

---

## Tech stack

| Layer | Choice |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose with Material 3 |
| Architecture | Clean Architecture + MVVM, `StateFlow` |
| Navigation | Navigation Compose |
| Dependency injection | Hilt (KSP) |
| Async | Kotlin Coroutines |
| Local storage | Preferences DataStore |
| Auth / backend | Firebase Authentication, Cloud Firestore |
| Google sign-in | Credential Manager + Google ID |
| Networking (prepared) | Retrofit + OkHttp |
| Build system | Gradle 8.7 + AGP 8.6, version catalog |
| Min / target / compile SDK | 26 / 35 / 35 |
| JVM target | 17 |

---

## Architecture

A single `:app` Gradle module organised into Clean Architecture packages:

```text
com.novavpn
  app/                 MainActivity shell, root view model, navigation
  core/
    common/            Outcome, Loadable, connectivity contract, formatters
    designsystem/      Theme tokens and reusable Material 3 components
    di/                Qualifiers (@ApplicationScope, @IoDispatcher)
    localization/      In-app locale + RTL provider
    network/           Connectivity observer, OkHttp client
    ui/                Shared composable error-message mapping
  data/                Real or not-configured implementations of domain repositories
    apps/ auth/ billing/ device/ preferences/ profile/ provider/
  domain/
    models/            Framework-free models
    repositories/      Interfaces the rest of the app depends on
    usecases/          Selection, filtering and split-tunneling rules
    validation/
  vpn/
    manager/           VpnConnectionManager - state coordination and auto-reconnect
  di/                  Hilt modules and bindings
  features/            One package per screen with its view model
    authentication/ home/ premium/ profile/ servers/ settings/ support/
```

Data flow: `UI (Compose) -> ViewModel -> use case / VpnConnectionManager -> repository interface -> implementation`.

Key rules enforced across the codebase:

- A simulated session is always `VpnSession.isDemo = true`; the UI never shows a
  protection claim for it.
- Statistics are nullable and render as "Unavailable" - never as an estimate.
- No hard-coded premium entitlement: the unconfigured billing repository always
  returns the free plan.
- Test doubles (such as `FakeVpnProvider`) live only in `app/src/test` and never ship.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the full description, including
state flow and security boundaries.

---

## Getting started

### Requirements

- Windows, macOS or Linux
- JDK 17
- Android SDK with platform 35 (or Android Studio with the bundled SDK)
- An Android device or emulator running API 26+
- Optional: a Firebase project (the committed `app/google-services.json` already
  points at the NovaVPN project)

### Build and run

1. Create `local.properties` in the project root pointing at your SDK:

   ```properties
   sdk.dir=C:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
   ```

   (Or just open the project in Android Studio, which generates it.)

2. Build the debug APK:

   ```powershell
   .\gradlew.bat :app:assembleDevDebug
   # or on macOS/Linux:
   ./gradlew :app:assembleDevDebug
   ```

3. Install on a connected device or emulator:

   ```powershell
   .\gradlew.bat :app:installDevDebug
   ```

   Or open the project in Android Studio and press Run.

> `app/google-services.json` is required by the Google Services Gradle plugin. If
> you replace it with your own Firebase configuration, also update
> `.firebaserc`/`firebase.json` - see [docs/FIREBASE_SETUP.md](docs/FIREBASE_SETUP.md).

### Tests

```powershell
# JVM unit tests
.\gradlew.bat :app:testDevDebugUnitTest

# Instrumented tests (requires a connected device/emulator)
.\gradlew.bat :app:connectedDevDebugAndroidTest

# Lint
.\gradlew.bat :app:lintDevDebug
```

---

## Project structure

```text
NovaVPN/
├── app/                          Android application module
│   ├── src/main/java/com/novavpn/  Clean Architecture packages (see above)
│   ├── src/main/res/              Resources (values, values-ar, values-b+ckb, ...)
│   ├── src/test/                  JVM unit tests
│   └── src/androidTest/           Instrumented Compose/device tests
├── admin-dashboard/              Static admin dashboard front-end shell
├── docs/                         Architecture, PRD, phase status, QA, risk, cost, ...
├── firebase/                     Firestore security rules and Firebase notes
├── gradle/                       Version catalog and Gradle wrapper
├── NovaVPN_Phase_by_Phase_Plan.md The authoritative product and engineering plan
├── build.gradle.kts              Root build file
├── settings.gradle.kts           Module and repository configuration
├── firebase.json / .firebaserc   Firebase CLI wiring
└── README.md
```

---

## Build variants

Only a `dev` distribution flavor exists: `devDebug` and `devRelease`. A
`production` flavor is added once a VPN provider is approved. `compileSdk` and
`targetSdk` (35) are re-checked at release time.

---

## Documentation

| Document | Purpose |
|---|---|
| [docs/README.md](docs/README.md) | Documentation index |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Package layout, real vs. not-configured sources, security boundaries |
| [docs/PRD.md](docs/PRD.md) | Product requirements summary and scope |
| [docs/PHASE_STATUS.md](docs/PHASE_STATUS.md) | What is done, blocked and decided |
| [docs/PROVIDER_EVALUATION.md](docs/PROVIDER_EVALUATION.md) | Provider comparison matrix |
| [docs/RISK_REGISTER.md](docs/RISK_REGISTER.md) | Risks, controls and mitigation status |
| [docs/COST_MODEL.md](docs/COST_MODEL.md) | Cost-model inputs and formulas |
| [docs/QA_CHECKLIST.md](docs/QA_CHECKLIST.md) | Test matrix and verification status |
| [docs/PRIVACY_POLICY_DRAFT.md](docs/PRIVACY_POLICY_DRAFT.md) | Draft privacy policy (needs legal review) |
| [docs/FIREBASE_SETUP.md](docs/FIREBASE_SETUP.md) | Firebase project setup notes |
| [docs/IOS_PLANNING.md](docs/IOS_PLANNING.md) | iOS feasibility outline |
| [NovaVPN_Phase_by_Phase_Plan.md](NovaVPN_Phase_by_Phase_Plan.md) | The master plan (single source of product truth) |

---

## Admin dashboard

`admin-dashboard/` is a dependency-free static front-end for the Phase 9 admin
modules (Overview, Users, Subscriptions, Servers, Plans, Announcements,
Notifications, Support, Analytics, Settings, Audit logs). Every module renders an
empty state; there is no backend connection yet, and the role selector is a
UI-only preview, not security.

Run it by opening `admin-dashboard/index.html` in a browser or serving the folder
with any static file server.

---

## Firebase backend

Firebase project: `novavpn-15922`.

- `firebase/firestore.rules` - default-deny security rules (deployed).
- `firebase.json` / `.firebaserc` - Firebase CLI configuration.
- Authentication providers: Email/Password and Google.

Useful commands:

```powershell
firebase deploy --only firestore:rules --project novavpn-15922
firebase deploy --only auth --project novavpn-15922
```

---

## Roadmap

The project follows a 15-phase plan (see [docs/PHASE_STATUS.md](docs/PHASE_STATUS.md)):

| Phase | Status |
|---|---|
| 0 - Feasibility & provider research | Partial - no provider selected |
| 1 - Foundation & design system | Done |
| 2 - Authentication | Partial - Google sign-in needs device verification |
| 3 - Provider & real VPN core | Blocked on provider decision |
| 4 - Server catalog | Partial - UI and logic ready, no catalog |
| 5 - Home dashboard & monitoring | Partial - awaits VPN engine |
| 6 - Settings, reconnect, split tunneling | Partial - enforcement awaits engine |
| 7 - Subscriptions & billing | Partial - awaits prices and Play Billing |
| 8 - One active device | Partial - backend enforcement missing |
| 9 - Admin dashboard | Partial - front-end only |
| 10 - Notifications & support | Partial |
| 11 - Localization & accessibility | Partial |
| 12 - Privacy, security, QA | Partial |
| 13 - Play launch | Blocked |
| 14 - iOS planning | Planning only |

Next steps are blocked on owner decisions: VPN provider and contract, launch
languages, pricing and plan benefits, free-tier terms and launch countries.

---

## Privacy and security notes

- No browsing history, DNS queries or traffic destinations are collected.
- No analytics or crash reporting is configured yet.
- No hardware identifiers are used for device identity; the app generates a UUID.
- Backup and device transfer are excluded (`data_extraction_rules.xml`).
- Entitlements, device policy and admin roles are backend concerns - the client
  never grants premium access. Firestore rules default to deny.
- The Firebase API key and client IDs in `google-services.json` are public
  identifiers, not secrets; access is controlled by Firestore security rules and
  Google's app/SHA restrictions.

---

## Third-party components

- Firebase, AndroidX, Jetpack Compose, Hilt, Retrofit and OkHttp are used under their respective licenses.

No license has been added to this repository yet.
