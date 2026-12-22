# iOS planning - Phase 14

**Status: planning only.** No iOS code exists and Android-specific VPN code must
not be reused unchanged.

## Steps

1. Review Apple's current requirements for VPN apps before designing:
   - Network Extension framework and the Packet Tunnel Provider.
   - Personal VPN / provider entitlements and App Store review guidelines.
   - Privacy nutrition labels, tracking rules and subscription rules.
   - OpenVPN support options on iOS (NetworkExtension plus an authorized engine).
2. Confirm the selected VPN provider supports iOS and grants distribution
   rights for it (a separate commercial question from Android).
3. Design a native iOS integration with the approved Apple framework and the
   provider SDK. Do not assume Android `VpnService` behavior maps to iOS.
4. Reuse backend APIs and business logic (auth, entitlements, device policy,
   server catalog) through the same interfaces where appropriate.
5. Build a separate Swift/SwiftUI (or agreed stack) UI and integration layer.
6. Repeat privacy, connection, billing and reliability testing for iOS.

## Architecture sketch

```text
iOS app (SwiftUI)
  Features: Home, Locations, Premium, Profile, Settings, Support
  Domain: same models mirrored from the backend contract
  VPN: NetworkExtension Packet Tunnel + provider engine
  Backend: existing Firebase/API services
```

## Deliverables for this phase

- iOS feasibility report (provider support, entitlements, review risks).
- iOS architecture document.
- Separate implementation and release plan.
- Test matrix covering connection lifecycle, leaks, background behavior,
  StoreKit subscriptions, and device policy.

## Acceptance criteria

- Provider and platform requirements are verified in writing.
- No unsupported reuse of Android VPN code.
- Apple privacy and store policies are satisfied.

## Open questions

- Is iOS a launch requirement or a later expansion?
- Does the chosen provider support iOS at the same commercial terms?
- Which payment channel applies (App Store rules differ from Google Play)?
