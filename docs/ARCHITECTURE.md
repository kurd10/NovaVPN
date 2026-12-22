# Architecture

## Overview

A single Android `:app` Gradle module organised into Clean Architecture packages
(plan §3.2). Kotlin, Jetpack Compose, Material 3, MVVM with `StateFlow`, Hilt DI,
DataStore preferences, Retrofit/OkHttp prepared for the future backend.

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
    apps/ auth/ billing/ device/ preferences/ provider/
  domain/
    models/            Framework-free models
    repositories/      Interfaces the rest of the app depends on
    usecases/          Selection, filtering and split-tunneling rules
    validation/
  vpn/
    manager/           VpnConnectionManager - state coordination and auto-reconnect
    (engine/service/monitoring/split are added with the real provider in Phase 3+)
  di/                  Hilt modules and bindings
  features/            One package per screen with its view model
    authentication/ home/ premium/ profile/ servers/ settings/ support/
```

## Real vs. not-configured sources

Firebase Authentication and Firestore are real. The VPN provider, billing and
backend device enforcement do not exist yet, so they use honest "not configured"
implementations rather than mock data:

| Domain boundary | Current implementation | UI |
|---|---|---|
| `VpnProvider` | `UnconfiguredVpnProvider` - no catalog, cannot connect | "VPN not available" |
| `AuthRepository` | `FirebaseAuthRepository` - real Firebase Authentication | Real sign-in |
| `UserProfileRepository` | `FirestoreUserProfileRepository` | Real profile storage |
| `BillingRepository` | `UnconfiguredBillingRepository` - free plan only | "Billing not configured" |
| `DeviceRepository` | `LocalDeviceRepository` - local metadata only | "Backend required" |
| Server catalog | None (no provider integrated) | Empty state |

Test doubles live only in `app/src/test` and are never shipped.

Rules enforced across the codebase:

- A simulated session is always `VpnSession.isDemo = true`; the UI never shows a
  protection claim for it.
- Statistics are nullable. `null` renders as "Unavailable", never as an estimate.
- No hard-coded premium entitlement: `UnconfiguredBillingRepository` always returns the
  free plan.
- No provider keys or secrets exist in the app because no provider is integrated.

## State and data flow

`UI (Compose) -> ViewModel -> use case / VpnConnectionManager -> repository interface -> implementation`

- View models expose immutable `StateFlow<UiState>`; screens are stateless
  `*Content` composables where practical, which keeps Compose UI tests simple.
- `VpnConnectionManager` owns the selected location, the provider state flow and
  the opt-in auto-reconnect policy. Reconnect is suppressed after a user
  disconnect and while offline.
- Preferences (theme, language, split tunneling, notifications, selected server)
  persist in a single Preferences DataStore.
- The root `MainViewModel` observes the theme/language preference so switching
  applies immediately without an activity restart.

## Security boundaries

- Entitlements, device policy and admin permissions are backend concerns. The
  client never grants premium access or claims verification.
- `firebase/firestore.rules` is a draft defaulting to deny; clients cannot write
  subscription, device or audit records.
- No hardware identifiers are used for device identity; the app generates a UUID.
- Backup and device transfer are excluded via `data_extraction_rules.xml`.
- No analytics or crash reporting is configured yet, so nothing is collected.

## Build variants

Only a `dev` distribution flavor exists (`devDebug`, `devRelease`) with
`BuildConfig.DEMO_BUILD = true`. A `production` flavor is added only after a
provider is approved (Phase 3). `compileSdk`/`targetSdk` are 35 and are re-checked
at release time (plan §13).

## Testing

- JVM unit tests: provider state machine, connection manager and auto-reconnect
  policy, server selection/filtering, split-tunneling exclusivity, preference
  mapping, formatters, validation and not-configured repositories.
- Instrumented Compose tests (written; require an emulator/device): navigation,
  not-configured disclosure on Home, unavailable statistics, RTL locale direction and
  theme persistence across activity recreation.
