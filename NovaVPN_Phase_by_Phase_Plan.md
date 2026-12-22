# NovaVPN — Phase-by-Phase Product & Engineering Plan

**Document version:** 1.0  
**Product:** NovaVPN  
**Initial platform:** Android  
**Primary technology:** Kotlin, Jetpack Compose, Firebase  
**VPN protocol:** OpenVPN  
**Delivery approach:** Build and validate in phases; do not present mock functionality as a working VPN.

---

## 1. Product Vision

NovaVPN is a public-facing VPN application intended for users in multiple countries. The first release targets Android. An iOS version may follow as a separate native implementation.

The app should provide:
- A clear, reliable VPN connection experience.
- Manual country selection and automatic/recommended server selection.
- Free and paid subscription options.
- Account, device, privacy, and notification controls.
- Transparent explanations of connection status, data use, and service limitations.
- An administration website for managing the service.

**Important:** NovaVPN is an app and service, not just a user interface. A real VPN requires an authorized provider or infrastructure, a compatible OpenVPN engine, valid server configurations, secure backend integration, and operational support. Until those are connected and verified, the app must clearly label connection behavior as a demo or test mode.

---

## 2. Confirmed Product Decisions

| Area | Decision |
|---|---|
| Product name | NovaVPN |
| Audience | Public users worldwide |
| First platform | Android |
| Future platform | iOS, planned separately |
| Language | Kotlin |
| UI framework | Jetpack Compose |
| UI components | Material 3 |
| Architecture | Clean Architecture + MVVM |
| VPN protocol | OpenVPN only |
| Provider | Not selected; evaluate before production integration |
| Server coverage target | 25–50 countries, subject to provider availability |
| Server selection | Manual country selection + automatic/recommended |
| Server information | Latency and availability; load only if provider supplies reliable data |
| Reconnection | Only when enabled by the user |
| Kill switch | In-app warning/protection information only; not a true system-level kill switch |
| Split tunneling | Include selected apps OR exclude selected apps; mutually exclusive modes |
| Connection dashboard | Duration, upload/download speeds, traffic totals, latency, and provider-supplied server load |
| Authentication | Email and Google sign-in |
| Email security | Email verification |
| Plans | Free, weekly, monthly, yearly |
| Free tier | No ads; unlimited time/data only if provider capacity, contract, and fair-use terms support it |
| Payments | Google Play Billing and website payments, subject to current policies and regional rules |
| Device policy | One active device at a time, with device transfer |
| Design | Minimal, professional |
| Themes | Dark and light |
| Navigation | Bottom navigation |
| Languages | Multilingual; proposed initial set: English, Arabic, Kurdish Sorani (confirm before release) |
| Backend | Firebase |
| Admin dashboard | Full web dashboard |
| Privacy/operations | Connection events, usage totals, and diagnostics only where necessary and disclosed |
| Analytics | Anonymous usage analytics and crash reports, with appropriate privacy controls |
| Notifications | Subscription expiry, maintenance, promotions, announcements; user controls |
| Support | Email, in-app support, WhatsApp |
| Launch | Public Google Play release |
| Branding | Final visual identity to be decided later |

---

## 3. Technical Architecture

### 3.1 Android stack

- Kotlin
- Jetpack Compose
- Material 3
- Clean Architecture + MVVM
- Kotlin Coroutines and StateFlow
- Hilt for dependency injection
- Retrofit and OkHttp for backend communication
- DataStore for user preferences
- Room only where structured offline/local data is genuinely needed
- Firebase Authentication
- Cloud Firestore
- Cloud Functions or Cloud Run for trusted backend operations
- Firebase App Check
- Firebase Cloud Messaging (FCM)
- Firebase Crashlytics
- Firebase Analytics, configured with privacy safeguards
- Firebase Remote Config where appropriate
- Android `VpnService` for Android OS VPN integration
- A provider-approved OpenVPN engine or SDK

**Architecture distinction:** Android `VpnService` provides the operating-system integration point. It is not, by itself, an OpenVPN protocol engine. The selected provider must supply or authorize a compatible engine/configuration approach and grant the commercial rights needed for NovaVPN.

### 3.2 Suggested package structure

```text
com.novavpn/
  app/
  core/
    common/
    security/
    network/
    database/
    designsystem/
  data/
    auth/
    provider/
    servers/
    billing/
    repositories/
  domain/
    models/
    repositories/
    usecases/
  vpn/
    engine/
    service/
    manager/
    monitoring/
    split/
  features/
    home/
    servers/
    authentication/
    premium/
    profile/
    settings/
    support/
  notifications/
  analytics/
  di/
```

### 3.3 Provider abstraction

Create a provider-independent interface so the app does not become tightly coupled to an unselected vendor.

Conceptual responsibilities:
- Fetch the available server catalog.
- Obtain an authorized connection profile or session.
- Start and stop a VPN session through the approved engine.
- Report connection state and supported statistics.
- Handle session expiry, errors, and provider outages.

Build a **mock provider** for UI and state-machine testing. Mock mode must be visibly identified and must never report that real internet traffic is protected.

### 3.4 Firebase and backend responsibilities

Firebase can support authentication, app data, notifications, analytics, and backend functions. Sensitive decisions must be enforced by trusted server-side code.

Suggested data model (adapt after the provider and security review):

```text
users/{uid}
  profile
  preferences

users/{uid}/devices/{deviceId}
  device metadata
  active status
  last seen

users/{uid}/subscription/current
  entitlement state
  source
  expiry information

servers/{serverId}
  country
  city
  availability
  latency (if measured reliably)
  load (only if supplied)

announcements/{announcementId}
supportTickets/{ticketId}
adminLogs/{logId}
```

Do not allow clients to grant themselves premium access, change authoritative subscription status, modify server credentials, or write privileged admin records. Apply strict Firestore Security Rules and server-side role checks.

### 3.5 Security principles

- Keep provider secrets, billing secrets, and administrative credentials on the backend.
- Never embed private API keys or privileged credentials in the Android app.
- Verify purchases on the backend.
- Treat backend entitlements as authoritative; do not trust a local `isPremium = true` flag.
- Use Firebase App Check and appropriate authentication/session controls.
- Use least-privilege admin roles and maintain audit logs.
- Do not collect browsing history, DNS query history, or traffic destinations as product analytics.
- Disclose operational connection events, usage totals, diagnostics, retention periods, and any provider-side collection accurately.
- Do not claim “no logs” unless the complete service chain and provider contract substantiate that claim.

---

# 4. Phase-by-Phase Delivery Plan

## Phase 0 — Feasibility, Provider Research, and Product Requirements

**Goal:** Confirm that NovaVPN can legally and technically operate as a consumer VPN before building production connection functionality.

### Tasks
1. Shortlist potential VPN infrastructure or white-label providers.
2. Obtain current technical documentation and commercial terms from each candidate.
3. Verify all of the following in writing:
   - Consumer internet VPN service support, not only business remote-access VPN.
   - OpenVPN protocol support.
   - Android-compatible SDK or supported engine integration.
   - API support for account/session provisioning and revocation.
   - Server list and country coverage.
   - Whether latency and server-load data are available.
   - Concurrent-device controls or a way to enforce one active device.
   - Free-tier economics and traffic limits.
   - Commercial white-label/resale rights.
   - Pricing model, minimum commitments, overage fees, and cancellation terms.
   - Support, uptime commitments, incident communication, and maintenance policy.
   - Data handling, logging, retention, jurisdiction, and subprocessors.
4. Confirm whether the provider permits a free plan with no ads and the intended paid plans.
5. Review Google Play requirements for VPN apps, subscriptions, disclosures, and website payment links.
6. Identify legal, privacy, consumer-protection, tax, and business requirements in intended launch markets.
7. Confirm the first-release language list and support operating model.

### Deliverables
- Provider comparison matrix.
- Provider documentation and written answers.
- Initial cost model.
- Product requirements document.
- Risk register and go/no-go recommendation.

### Acceptance criteria
- At least one provider passes technical, commercial, and privacy due diligence.
- OpenVPN Android integration is documented and approved.
- Costs and service limitations are understood.
- No production VPN implementation begins based on unverified provider claims.

---

## Phase 1 — Project Foundation and Design System

**Goal:** Create a clean, compiling Android project with the app shell and testable architecture.

### Tasks
1. Create the Kotlin Android project.
2. Configure Gradle and dependency versions.
3. Set up Clean Architecture and MVVM boundaries.
4. Add Hilt dependency injection.
5. Add Compose Material 3.
6. Implement dark and light themes.
7. Define typography, spacing, shapes, icons, and reusable components.
8. Add bottom navigation and screen routing.
9. Add loading, empty, error, and offline UI states.
10. Add a development configuration and build variants.
11. Add basic unit-test and Compose UI-test infrastructure.
12. Add a provider-independent `VpnProvider` interface and mock implementation.

### Initial screens
- Home
- Locations
- Premium
- Profile
- Settings
- Support

### Deliverables
- Compiling Android project.
- Reusable design system.
- Working navigation.
- Theme switching.
- Mock provider and testable connection-state model.

### Acceptance criteria
- Project builds and launches on a supported Android emulator/device.
- All navigation destinations open.
- Theme selection persists.
- Mock states are visibly marked as demo/test.
- No screen falsely claims that real VPN protection is active.

---

## Phase 2 — Authentication and Account Foundation

**Goal:** Implement secure user accounts and profile management.

### Tasks
1. Integrate Firebase Authentication.
2. Implement email registration and sign-in.
3. Implement email verification.
4. Integrate Google sign-in using supported current Android/Firebase methods.
5. Implement sign-out.
6. Implement account/profile screen.
7. Handle loading, invalid credentials, network errors, and verification states.
8. Add secure session handling.
9. Add account deletion and data-deletion request flows where required.
10. Add basic Firestore Security Rules and tests.

### Deliverables
- Email and Google authentication.
- Verified-email state.
- Profile screen.
- Secure Firestore access rules.

### Acceptance criteria
- Users can register, verify email, sign in, and sign out.
- Unauthorized users cannot read another user's private data.
- Privileged fields cannot be modified by the client.
- Error messages are clear and do not expose sensitive implementation details.

---

## Phase 3 — Provider Integration and Real VPN Core

**Goal:** Connect NovaVPN to an authorized OpenVPN provider and establish genuine VPN sessions.

### Prerequisites
- Phase 0 provider approval.
- Provider SDK/engine and API documentation.
- Confirmed commercial rights.
- Secure backend integration design.

### Tasks
1. Implement the selected provider adapter behind `VpnProvider`.
2. Implement backend-mediated session/configuration provisioning.
3. Integrate the provider-approved OpenVPN engine.
4. Implement Android `VpnService` lifecycle integration as required by the engine.
5. Request and handle Android VPN permission.
6. Implement connect, disconnect, and connection-state transitions.
7. Handle permission denial and revocation.
8. Handle provider authentication and session expiry.
9. Handle server unavailable, timeout, and network-loss errors.
10. Ensure cancellation and cleanup are safe when connection attempts fail.
11. Add a clear distinction between connecting, connected, disconnecting, disconnected, and error states.
12. Verify that “connected” is reported only after the engine/provider confirms a real session.

### Deliverables
- Real OpenVPN connection flow.
- Provider adapter.
- Secure session provisioning.
- Connection state machine.
- Error and recovery handling.

### Acceptance criteria
- A real connection can be established and terminated through the approved provider.
- UI state matches engine/provider state.
- Failed connection attempts do not leave stale “connected” UI.
- Credentials and privileged provider secrets are not exposed in the app.
- Traffic-protection claims are based on verified behavior, not a mock state.

---

## Phase 4 — Server Catalog and Selection

**Goal:** Provide a reliable country/server selection experience.

### Tasks
1. Fetch the server catalog from the trusted backend/provider.
2. Display supported countries and cities.
3. Add manual country selection.
4. Add automatic/recommended server selection.
5. Display availability.
6. Display measured latency only when the measurement method is reliable.
7. Display server load only if the provider supplies it.
8. Add search and country filtering.
9. Add favorites or recent locations if useful.
10. Handle empty catalogs and provider outages.
11. Apply plan eligibility rules for free and premium locations.

### Deliverables
- Locations screen.
- Server selection logic.
- Server availability and metadata states.

### Acceptance criteria
- Users can select an eligible available location.
- Unavailable servers cannot be selected as available.
- Latency/load values are not fabricated.
- Automatic selection chooses only eligible, available servers.

---

## Phase 5 — Home Dashboard and Connection Monitoring

**Goal:** Build the main connection experience and display trustworthy session statistics.

### Tasks
1. Add a clear connect/disconnect control.
2. Display selected country/server.
3. Display connection status.
4. Display session duration.
5. Display upload and download speeds where supported.
6. Display traffic totals where supported.
7. Display latency where measured.
8. Display server load only when supplied by the provider.
9. Handle app background/foreground transitions.
10. Handle Wi-Fi/mobile network changes.
11. Handle unexpected engine termination.
12. Ensure monitoring does not keep unnecessary background work alive.

### Deliverables
- Home dashboard.
- Connection monitoring.
- Reliable statistics presentation.

### Acceptance criteria
- Statistics correspond to the active session and have clear units.
- Unsupported statistics are omitted or marked unavailable, not invented.
- UI recovers correctly after app process or network interruptions.

---

## Phase 6 — Settings, Reconnection, Split Tunneling, and Protection Information

**Goal:** Add user-controlled connection preferences and accurately explain Android protection options.

### Tasks
1. Add an opt-in automatic reconnection setting.
2. Reconnect only when the user has enabled it and platform/provider conditions permit.
3. Implement split tunneling:
   - Include selected apps.
   - Exclude selected apps.
   - Only one mode active at a time.
4. Verify split-tunneling compatibility with the selected OpenVPN engine.
5. Persist preferences using DataStore.
6. Add notification preferences.
7. Add theme and language preferences.
8. Explain Android Always-on VPN and lockdown options where supported by the OS and app configuration.
9. Clearly label any in-app warning as informational only.

### Important protection limitation
An in-app warning is **not** a true system-level kill switch and cannot guarantee that traffic is blocked if the VPN disconnects. Do not advertise it as a kill switch. If supported, guide users to Android's system-level Always-on VPN/Block connections without VPN settings and validate the behavior on supported Android versions.

### Deliverables
- Settings screen.
- Reconnection preference.
- Split-tunneling controls.
- Accurate protection explanations.

### Acceptance criteria
- Reconnection remains off unless enabled by the user.
- Split-tunneling modes are mutually exclusive and tested.
- Unsupported engine features are disabled with a clear explanation.
- No false kill-switch claims.

---

## Phase 7 — Subscription, Billing, and Entitlements

**Goal:** Implement Free, Weekly, Monthly, and Yearly plans with secure entitlement handling.

### Tasks
1. Define plan IDs, prices, benefits, and eligibility rules.
2. Integrate Google Play Billing for applicable in-app purchases.
3. Implement purchase acknowledgement and backend verification.
4. Implement restore-purchase flow.
5. Implement subscription expiry and renewal state handling.
6. Implement backend entitlement checks.
7. Design website payment integration only after policy and regional review.
8. Ensure Play and permitted website purchase channels resolve into one trusted entitlement model.
9. Handle refunds, cancellations, grace periods, and billing errors.
10. Show clear plan details and renewal terms before purchase.

### Deliverables
- Premium screen.
- Purchase and restore flows.
- Backend entitlement service.
- Subscription status UI.

### Acceptance criteria
- Premium access is granted only after trusted verification.
- Expired, refunded, or revoked subscriptions are handled correctly.
- Purchase state is consistent across app sessions and supported devices.
- Website payment flows comply with current platform rules and regional exceptions.

---

## Phase 8 — One-Active-Device Policy and Device Transfer

**Goal:** Enforce one active device per account through the backend.

### Tasks
1. Register a device after authenticated sign-in.
2. Assign a secure app-generated device identifier; avoid unnecessary hardware identifiers.
3. Maintain an authoritative active-device record on the backend.
4. Implement session lease/heartbeat or equivalent provider-supported session tracking.
5. Revoke or expire the previous device session when a permitted transfer occurs.
6. Add a device-transfer flow.
7. Handle stale sessions and devices that go offline.
8. Log administrative/device-policy events with limited retention.

### Deliverables
- Device management UI.
- Backend device enforcement.
- Device transfer flow.

### Acceptance criteria
- Only one device is authorized as active at a time.
- Device transfer is explicit and understandable.
- Stale sessions recover safely.
- The client cannot bypass the policy by changing local preferences.

---

## Phase 9 — Admin Web Dashboard

**Goal:** Provide authorized staff with operational management tools.

### Modules
1. **Overview:** users, active sessions, subscriptions, service status, and high-level analytics.
2. **Users:** search, account status, support context, and permitted account actions.
3. **Subscriptions:** entitlement status and billing-support information; do not expose payment secrets.
4. **Servers:** country catalog, availability, provider status, and maintenance state.
5. **Plans and promotions:** plan metadata and approved promotional settings.
6. **Announcements:** create and schedule service announcements.
7. **Notifications:** send targeted operational messages with authorization and audit trail.
8. **Support tickets:** view, assign, and respond to support requests.
9. **Analytics:** aggregated, privacy-conscious usage and reliability data.
10. **Settings:** service configuration with role restrictions.
11. **Audit logs:** record sensitive admin actions.

### Tasks
1. Define admin roles and permissions.
2. Build secure admin authentication.
3. Enforce role checks on the backend.
4. Implement dashboard modules.
5. Add confirmation for destructive or high-impact actions.
6. Add audit logging.
7. Add pagination, filtering, and safe error handling.

### Deliverables
- Admin web application.
- Role-based access control.
- Audit logs.

### Acceptance criteria
- Only authorized roles can access administrative operations.
- Backend enforces permissions, not just hidden UI controls.
- Sensitive actions are logged.
- User and subscription data are limited to legitimate operational needs.

---

## Phase 10 — Notifications and Customer Support

**Goal:** Give users useful service updates and accessible support.

### Tasks
1. Add subscription-expiry notifications.
2. Add maintenance and outage announcements.
3. Add optional promotions and product announcements.
4. Provide user controls for notification categories.
5. Add in-app support/contact flow.
6. Add support email contact.
7. Add WhatsApp contact link only after the official support number and operating process are established.
8. Add support-ticket status and responses if included in the backend.
9. Avoid sending promotional notifications without appropriate consent.

### Deliverables
- Notification preferences.
- FCM integration.
- Support entry points.

### Acceptance criteria
- Users can control non-essential notifications.
- Critical service messages are distinguishable from promotions.
- Support contact routes are valid and monitored.

---

## Phase 11 — Localization, Accessibility, and UI Quality

**Goal:** Prepare a polished multilingual experience.

### Tasks
1. Confirm initial supported languages.
2. Implement English, Arabic, and Kurdish Sorani if approved.
3. Add RTL layout support for Arabic and Kurdish screens where appropriate.
4. Check mixed-direction text, numbers, IP addresses, and technical strings.
5. Add accessible labels and scalable text.
6. Test contrast in dark and light themes.
7. Ensure layouts work across common phone sizes and orientations.
8. Review translations with fluent human reviewers.
9. Keep error and billing messages accurate in every language.

### Deliverables
- Localization resources.
- RTL support.
- Accessibility and responsive UI review.

### Acceptance criteria
- No critical screen has missing or broken translations.
- RTL layouts remain usable.
- Text scaling does not hide essential controls.
- Technical values display correctly in mixed-direction layouts.

---

## Phase 12 — Privacy, Security, Reliability, and QA

**Goal:** Validate the service before public launch.

### Test areas
- Email and Google authentication.
- Email verification.
- Real connect/disconnect.
- Invalid provider credentials.
- Expired provider sessions.
- Server unavailable.
- Wi-Fi/mobile network switching.
- App background/foreground.
- VPN permission denied or revoked.
- Unexpected app or engine termination.
- DNS and IPv6 leak behavior.
- Split-tunneling behavior.
- Android Always-on VPN/lockdown behavior where supported.
- Subscription purchase, restore, expiry, refund, and cancellation.
- One-device enforcement and device transfer.
- Firestore security rules.
- Admin role restrictions and audit logs.
- Notification preferences.
- Localization and RTL.
- Battery and performance behavior.
- Crash and recovery behavior.

### Privacy and security review
- Review data collected by NovaVPN and the provider.
- Document data purpose, access, retention, deletion, and sharing.
- Review provider contracts and subprocessors.
- Review backend secrets and access policies.
- Run security tests on API authorization and Firestore rules.
- Ensure diagnostics do not contain browsing history, DNS queries, or traffic destinations.
- Prepare a truthful privacy policy and in-app disclosures.

### Deliverables
- QA report.
- Security review.
- Privacy documentation.
- Release-blocker list and resolution evidence.

### Acceptance criteria
- No unresolved critical security or privacy issue.
- Connection status and protection claims are verified.
- Billing and device policies pass end-to-end tests.
- Crash and network-recovery behavior is acceptable.

---

## Phase 13 — Google Play Preparation and Public Launch

**Goal:** Release a compliant and supportable Android application.

### Tasks
1. Prepare app icon, screenshots, feature graphics, and store description.
2. Prepare privacy policy and terms of service.
3. Complete Google Play app-content, data-safety, and VPN-related declarations as applicable.
4. Confirm target API and SDK requirements at release time.
5. Configure signing and secure release keys.
6. Run internal testing.
7. Run closed testing where required.
8. Resolve review feedback and policy issues.
9. Publish staged rollout.
10. Monitor crash reports, connection success, provider health, support tickets, and subscription issues.
11. Prepare rollback and incident-response procedures.

### Deliverables
- Signed release build.
- Play Store listing.
- Policy and privacy documentation.
- Launch monitoring plan.

### Acceptance criteria
- Store declarations match actual app and provider behavior.
- Production provider is active and tested.
- Support and incident processes are ready.
- Rollout can be paused if serious issues occur.

---

## Phase 14 — iOS Planning and Expansion

**Goal:** Plan an iOS release without assuming the Android VPN implementation can be reused unchanged.

### Tasks
1. Review Apple's current VPN, Network Extension, subscription, and privacy requirements.
2. Confirm provider support for iOS and commercial distribution rights.
3. Design a native iOS VPN integration using the approved Apple framework and provider SDK.
4. Reuse backend APIs and business logic where appropriate.
5. Build a separate iOS UI and integration layer.
6. Repeat privacy, connection, billing, and reliability testing.

### Deliverables
- iOS feasibility report.
- iOS architecture.
- Separate implementation and release plan.

### Acceptance criteria
- iOS provider and platform requirements are verified.
- No unsupported reuse of Android-specific VPN code.
- iOS privacy and store policies are satisfied.

---

# 5. Core App Screens

## Home
- Connect/disconnect control.
- Connection state.
- Selected country/server.
- Session duration.
- Upload/download speed.
- Traffic totals.
- Latency and server load only when available.

## Locations
- Country and city list.
- Search/filter.
- Availability.
- Latency when measured.
- Automatic/recommended selection.
- Plan eligibility labels.

## Premium
- Free, weekly, monthly, yearly plans.
- Clear plan benefits and renewal terms.
- Purchase and restore controls.
- Current subscription state.

## Profile
- Account details.
- Verification status.
- Active device.
- Device transfer.
- Sign out and account management.

## Settings
- Auto-reconnect.
- Split tunneling.
- Theme.
- Language.
- Notification preferences.
- Privacy information.
- Android system VPN protection guidance.

## Support
- In-app support.
- Email support.
- WhatsApp support, once configured.
- Service status and common troubleshooting information.

---

# 6. Cost and Budget Planning

Do not set a final budget until provider quotations and expected usage are available.

Build a cost model with these categories:

| Cost category | What must be estimated |
|---|---|
| VPN provider | Active users, bandwidth, traffic, server access, minimum commitments |
| Backend | Firebase usage, Cloud Functions/Run, database reads/writes, storage |
| Google Play | Developer account and applicable billing/service fees |
| Website | Domain, hosting, payment provider fees, security |
| Admin dashboard | Development, hosting, maintenance |
| Support | Staff time, email/helpdesk, WhatsApp operations |
| Legal/privacy | Business setup, contracts, privacy and policy review |
| QA/security | Device testing, security review, monitoring |
| Marketing | Store assets, campaigns, user acquisition |
| Contingency | Provider price changes, traffic spikes, incidents |

### Budget model inputs
- Expected monthly active users.
- Percentage of free and paid users.
- Average traffic per user.
- Peak concurrent sessions.
- Countries and server locations required.
- Provider billing method and overage rates.
- Support workload.
- Target operating margin.

**Important:** “Unlimited free data” can create substantial provider costs. Confirm the provider's capacity, fair-use rules, and commercial terms before promising unlimited access.

---

# 7. Key Risks and Controls

| Risk | Control |
|---|---|
| Provider does not support the required OpenVPN integration | Require SDK/API documentation and a technical proof of concept before commitment |
| Provider's commercial rights are insufficient | Obtain written white-label/resale and distribution authorization |
| Free usage becomes too expensive | Model bandwidth costs and define sustainable plan limits before launch |
| App reports false protection | Tie connected state to verified engine/provider state |
| In-app warning is mistaken for a kill switch | Explain that it is not system-level traffic blocking |
| Client tampers with premium status | Verify entitlements on trusted backend |
| Multiple devices use one account | Backend-authoritative device/session enforcement |
| Sensitive provider credentials leak | Keep privileged secrets server-side |
| Privacy claims conflict with provider logging | Audit the complete service chain and publish accurate disclosures |
| Play/payment policy violation | Review current policies and regional rules before enabling payment flows |
| Split tunneling behaves differently across devices | Validate against the selected engine and Android versions |
| Server metrics are inaccurate | Display only provider-supplied or reliably measured values |

---

# 8. Definition of Done

NovaVPN is ready for public release only when all of the following are true:

- A provider has passed technical, commercial, and privacy review.
- Real OpenVPN connections work through an authorized engine.
- The app never presents mock mode as real protection.
- Authentication and backend security are tested.
- Server selection reflects real availability.
- Connection statistics are genuine and correctly labeled.
- Reconnection and split tunneling work as documented.
- The app does not misrepresent an in-app warning as a kill switch.
- Billing and entitlements are verified by the backend.
- One-active-device policy and transfer are tested.
- Admin permissions are enforced server-side and audited.
- Privacy policy and data disclosures match actual collection and provider practices.
- Critical QA and security issues are resolved.
- Google Play declarations and listing are accurate.
- Support and incident-response processes are ready.

---

# 9. Recommended Build Order

The recommended order is:

1. **Phase 0:** Provider feasibility and commercial review.
2. **Phase 1:** Kotlin project foundation and design system.
3. **Phase 2:** Authentication and account foundation.
4. **Phase 3:** Real provider/OpenVPN integration.
5. **Phase 4:** Server catalog and selection.
6. **Phase 5:** Home dashboard and connection monitoring.
7. **Phase 6:** Settings, reconnection, split tunneling, and protection information.
8. **Phase 7:** Subscriptions and billing.
9. **Phase 8:** One-active-device policy.
10. **Phase 9:** Admin dashboard.
11. **Phase 10:** Notifications and support.
12. **Phase 11:** Localization and accessibility.
13. **Phase 12:** Privacy, security, reliability, and QA.
14. **Phase 13:** Google Play launch.
15. **Phase 14:** iOS planning and expansion.

Some phases can be developed in parallel after their dependencies are clear. However, production VPN functionality must not move ahead of provider verification.

---

## 10. Immediate Next Step: NovaVPN Technical Foundation v1

Start with a clean, compiling Android project that includes:

- Kotlin and Jetpack Compose.
- Material 3 design system.
- Clean Architecture + MVVM.
- Hilt dependency injection.
- Dark and light themes.
- Bottom navigation.
- Home, Locations, Premium, Profile, and Settings screen shells.
- Firebase development configuration.
- Provider-independent `VpnProvider` interface.
- Mock provider with clearly labeled demo states.
- Unit and UI test foundation.

**Do not** add fake VPN functionality, hard-coded premium access, fake server metrics, or a fake connected status.

### Foundation v1 completion criteria
- The app builds and launches.
- Navigation works.
- Theme preference persists.
- Mock connection states can be tested.
- The UI clearly distinguishes demo mode from real VPN service.
- The project is ready for the selected provider to be integrated after Phase 0.

---

## 11. Decisions Still to Confirm

These are intentionally left open until reliable information is available:

- Final VPN provider and contract.
- Final launch language list.
- Exact free-tier traffic/fair-use terms.
- Exact weekly, monthly, and yearly prices.
- Whether website payments are permitted for the target markets and app distribution model.
- Final visual branding, icon, and store assets.
- Exact data-retention periods for operational records and diagnostics.
- Expected user count, traffic, and operating budget.
- Launch countries and support hours.

**Project principle:** Build in verified stages. Every feature must be real, secure, testable, and accurately described before it is presented as production-ready.
