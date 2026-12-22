# Phase status

Status legend: **Done** (verified locally) · **Partial** (artifacts exist, external dependency missing) · **Blocked** (needs an owner decision, account or provider) · **Not started**

| Phase | Status | What exists | What is missing / blocked |
|---|---|---|---|
| 0 - Feasibility & provider research | Partial | Provider evaluation matrix, risk register, cost-model template, PRD | No provider contacted or selected; no quotations, legal review or go/no-go |
| 1 - Foundation & design system | Done | Gradle project, Clean Architecture packages, Hilt, Material 3 light/dark, navigation, states, build variants, tests, `VpnProvider` + unconfigured provider | Launched and visually verified on MuMu Player (Android 15) |
| 2 - Authentication | Partial | Real Firebase email/password + Google sign-in code, Credential Manager, Firestore profile repository, rules deployed | Email registration/sign-out and Firestore profile verified on device; Google sign-in needs an interactive Google account test; release SHA pending |
| 3 - Provider & real VPN core | Blocked | Provider-independent interface, connection state machine, error mapping | Provider selection, engine/SDK, Android `VpnService` integration, VPN permission flow |
| 4 - Server catalog | Partial | Locations UI (honest empty state), search/filter/eligibility/auto-select logic, availability states | Live catalog and measured latency/load from provider |
| 5 - Home dashboard & monitoring | Partial | Home shows the real not-configured state; session duration and stats UI are guarded against simulated sessions | VPN engine, real statistics, network-change handling, background monitoring |
| 6 - Settings, reconnect, split tunneling | Partial | DataStore settings, opt-in auto-reconnect with tests, include/exclude UI, protection guidance | Engine split-tunneling enforcement and Android VPN permission |
| 7 - Subscriptions & billing | Partial | Premium UI with all plans, honest unavailable states, entitlement boundary | Prices/benefits decisions, Play Billing, website payments, backend verification |
| 8 - One active device | Partial | Device info screen, app-generated device ID, policy explanation | Backend enforcement, session lease, real transfer |
| 9 - Admin dashboard | Partial | All modules as a front-end shell with empty states, UI-only role preview | Backend, admin auth, server-side role checks, audit logging |
| 10 - Notifications & support | Partial | Notification category preferences, support/troubleshooting screens | FCM, backend, official support channels |
| 11 - Localization & accessibility | Partial | In-app locale switching, RTL provider, technical-value LTR handling, draft Arabic/Kurdish resources | Confirmed language list, fluent human review, device-level accessibility audit |
| 12 - Privacy, security, QA | Partial | Privacy summary, QA checklist, security review notes, unit tests | Leak testing, billing/device end-to-end, rules tests, pen-test-level review |
| 13 - Play launch | Blocked | None | Play Console, signing keys, provider, policies, store assets |
| 14 - iOS planning | Partial | Planning document | Nothing implemented (separate native project) |

No mock or demo data ships in the app. Test doubles (such as `FakeVpnProvider`) exist only in `src/test`.

## Verification evidence

Commands run in this workspace:

```powershell
gradle :app:assembleDevDebug          # BUILD SUCCESSFUL
gradle :app:assembleDevRelease        # BUILD SUCCESSFUL
gradle :app:testDevDebugUnitTest      # BUILD SUCCESSFUL - 44 JVM tests, 0 failures
gradle :app:compileDevDebugAndroidTestKotlin  # instrumented tests compile
gradle :app:connectedDevDebugAndroidTest      # 12 instrumented tests pass on MuMu Player (Android 15)
gradle :app:lintDevDebug              # 0 errors; only dependency/target-SDK advisories
node --check admin-dashboard/app.js    # syntax OK
firebase apps:list --project novavpn-15922          # 2 Android apps
firebase deploy --only auth --project novavpn-15922 # providers enabled
firebase firestore:databases:list --project novavpn-15922  # (default) in europe-west3
firebase deploy --only firestore:rules --project novavpn-15922  # rules released
```

Not run:

- Interactive Google Sign-in with a real Google account (requires an account owner).
- Firestore rules unit tests - would download the Firebase emulator outside the workspace; needs approval.
- Testing on API 26 (the emulator runs Android 15 / API 35).

## Decisions needed

From plan §11, none of these can be guessed:

1. **VPN provider and contract** - blocks Phase 3 and everything real-VPN.
2. **Launch languages** - English only? Arabic? Kurdish Sorani? Needs confirmation and professional translators.
3. **Free-tier traffic/fair-use terms.**
4. **Weekly/monthly/yearly prices and plan benefits.**
5. **Website payments** - permitted or not for target markets.
6. **Final branding, icon and store assets.**
7. **Data-retention periods** for operational records, diagnostics and support.
8. **Expected users, traffic and operating budget.**
9. **Launch countries and support hours.**
10. **Tool approval:** may I run the Firebase emulator (downloads artifacts outside the workspace) to test the Firestore rules?

Open decisions do not block continued UI/domain work, but they block any production-ready claim.
