# QA checklist

Status reflects this workspace. `Automated` = covered by JVM unit tests that ran.
`Written` = instrumented test exists but cannot run without an emulator/device.
`Manual` = needs a human on a device. `Blocked` = dependency missing.

## Build & static checks

| Item | Status | Evidence |
|---|---|---|
| Debug build | Automated | `gradle :app:assembleDevDebug` |
| Release build | Automated | `gradle :app:assembleDevRelease` |
| Android lint | Automated | `gradle :app:lintDevDebug` - 0 errors |
| Instrumented test sources compile | Automated | `gradle :app:compileDevDebugAndroidTestKotlin` |
| Admin dashboard JS syntax | Automated | `node --check admin-dashboard/app.js` |
| App launch on emulator/device | Automated | Launched on MuMu Player - Android 15 (API 35) |
| Instrumented Compose tests | Automated | `gradle :app:connectedDevDebugAndroidTest` - 12 tests pass on MuMu |

## Functional test areas (plan §12)

| Area | Status | Notes |
|---|---|---|
| Email authentication | Verified on device | Firebase implementation; live registration/sign-out test passed on MuMu |
| Google sign-in | Partial | Credential Manager + web client configured; interactive account test pending |
| Email verification | Partial | Verification email sent on registration; resend from Profile; status refresh requires re-login |
| Real connect/disconnect | Blocked | Provider not selected |
| Connection manager logic | Automated | `VpnConnectionManagerTest` with a test-only fake provider |
| Auto-reconnect policy (off by default, no reconnect after user disconnect, offline) | Automated | `VpnConnectionManagerTest` |
| Invalid provider credentials / expired session | Partial | Error mapping exists; real engine blocked |
| Server unavailable | Blocked | Requires a real VPN engine |
| Wi-Fi/mobile switching | Blocked | Needs real engine/network handling |
| App background/foreground | Manual | Compose lifecycle only; no monitoring service yet |
| VPN permission denied/revoked | Blocked | `VpnService` integration missing |
| Unexpected engine termination | Partial | Reconnect logic tested with a test-only fake; no real engine |
| DNS / IPv6 leaks | Blocked | No tunnel to test; requires provider |
| Split-tunneling behavior | Partial | Include/exclude exclusivity and persistence tested; enforcement blocked |
| Always-on VPN / lockdown | Manual | Guidance only; behavior belongs to Android |
| Subscription purchase/restore/expiry/refund | Blocked | Billing not configured |
| One-device enforcement and transfer | Blocked | Backend missing |
| Firestore security rules | Partial | Rules deployed and compile; emulator tests pending approval |
| Admin role restrictions and audit logs | Blocked | Front-end only; server enforcement missing |
| Notification preferences | Automated (mapping) + Manual (UI) | Promotions default off |
| Localization/RTL | Verified on device | Arabic RTL screenshot; 12 instrumented tests include language switching; drafts need fluent review |
| Accessibility | Manual | Labels, 48dp targets and non-color-only status implemented; TalkBack audit pending |
| Battery and performance | Blocked | Nothing runs on a device yet |
| Crash and recovery | Partial | Error states implemented; Crashlytics not configured |

## Manual checks before any release

- [ ] Install on API 26 and the current API level.
- [ ] Rotate the device, use large font scale (200%), test TalkBack.
- [ ] Switch to Arabic and verify RTL screens, mixed-direction IDs, numbers and IP values.
- [ ] Toggle airplane mode on every screen.
- [ ] Verify theme persists after process death.
- [ ] Verify no screen claims protection without a verified VPN engine session.
- [ ] Confirm no screen claims real protection or shows invented values.
- [ ] Run the instrumented tests: `gradlew :app:connectedDevDebugAndroidTest`.
