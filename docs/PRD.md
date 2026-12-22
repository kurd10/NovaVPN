# Product requirements (summary)

The authoritative product plan is `NovaVPN_Phase_by_Phase_Plan.md`. This page
summarises the requirements for the current build and what is deliberately not
included.

## Product

NovaVPN is a public-facing consumer VPN for Android (iOS later, separately).
It offers manual and automatic location selection, free and paid plans,
account/device controls, privacy-conscious settings and an admin web dashboard.
A real VPN requires a selected provider, an authorized OpenVPN engine, backend
integration and operational support.

## Current build scope - Technical Foundation v1 (development)

Included:

- Compiling Android app with Material 3 dark/light themes and persisted theme and
  language preferences.
- Bottom navigation across Home, Locations, Premium, Profile and Settings, with
  Support, Authentication, Devices, Split tunneling, Notifications, Language,
  Privacy and About routes.
- Provider-independent `VpnProvider` with an honest unconfigured implementation
  (no mock data ships) and a unit-tested connection manager.
- Firebase Authentication (email/password and Google via Credential Manager)
  backed by project `novavpn-15922`, with a Firestore-backed public profile.
- Loading, empty, error and offline states; search and filtering.
- Split-tunneling selection UI (include OR exclude), persisted locally.
- Notification-category preferences, device information, support and privacy screens.
- Draft English strings plus localization scaffolding (see Language screen).
- Firestore security rules and an admin dashboard front-end shell with empty states.

Explicitly excluded / not claimed:

- Real VPN connections or traffic protection of any kind.
- Android `VpnService` integration and VPN permission flow (Phase 3, blocked on provider).
- FCM push delivery, Crashlytics, Analytics and Remote Config.
- Real account deletion (requires a trusted backend flow).
- Google Play Billing, website payments, real entitlements.
- Backend-enforced one-device policy and transfer.
- A production admin backend.
- Any kill-switch claim: the in-app text is informational only.

## Functional requirements by area

| Area | Requirement | Status |
|---|---|---|
| Connection | State machine distinguishes all states and never reports connected before the provider confirms | Verified with a test-only fake provider |
| Connection | Mock states visibly labelled | Implemented |
| Locations | Search/filter; unavailable servers not selectable; automatic selection only eligible/available; no invented latency/load | Implemented; empty state until a provider is integrated |
| Home | Duration is real elapsed time; unsupported stats marked unavailable | Implemented |
| Settings | Auto-reconnect off by default; theme/language persisted; protection guidance is honest | Implemented |
| Split tunneling | Include/exclude mutually exclusive; persisted; clearly not enforced | Implemented UI + rules |
| Premium | Free/weekly/monthly/yearly visible; no invented prices; no purchase until billing exists | Implemented |
| Account | Registration/sign-in (email + Google), verification, profile | Firebase implemented; device test pending |
| Devices | One-device policy explained; transfer unavailable | UI only |
| Notifications | Category preferences with promotions off by default | Preferences only |
| Support | Entry points and troubleshooting; no invented contact channels | UI only |
| Privacy | Accurate in-app summary and draft policy | Draft |
| Admin | All Phase 9 modules as front-end shell with empty states | Front-end only |

## Non-functional requirements

- Accessibility: semantic labels, 48dp touch targets, text scaling-friendly
  layouts, no color-only status (labels accompany colors).
- RTL: layout direction provided by locale, logical start/end spacing, technical
  values forced LTR.
- Privacy: no browsing history, DNS queries or traffic destinations; no analytics
  configured; no secrets in the app.
- Security: entitlements and roles are never trusted from the client.

## Open product decisions

See [PHASE_STATUS.md](PHASE_STATUS.md#decisions-needed) and plan §11.
