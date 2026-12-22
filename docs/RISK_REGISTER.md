# Risk register

Derived from plan §7. Status reflects this workspace only.

| ID | Risk | Impact | Control | Status |
|---|---|---|---|---|
| R1 | Provider lacks the required OpenVPN Android integration | Cannot build the core | Require SDK/API documentation and a proof of concept before commitment | Open - provider not selected |
| R2 | Provider commercial rights are insufficient | Legal exposure | Written white-label/resale/distribution authorization | Open |
| R3 | Free usage becomes too expensive | Business failure | Model bandwidth costs and set sustainable limits before launch | Open - cost model has no numbers yet |
| R4 | App reports false protection | User harm, trust, policy | Connected state tied to engine/provider; no simulated provider ships in the app | Mitigated; real engine pending |
| R5 | In-app warning mistaken for a kill switch | User harm | Copy states there is no system-level kill switch; guides to Android settings | Mitigated in copy; no kill switch exists |
| R6 | Client tampers with premium status | Revenue loss | Backend-authoritative entitlements; the app always reports free | Architecturally prepared; backend pending |
| R7 | Multiple devices share one account | Revenue, capacity | Backend device/session enforcement | Open - backend pending |
| R8 | Provider credentials leak | Abuse, cost | Secrets stay server-side; none in app | Mitigated by absence; verify when integrated |
| R9 | Privacy claims conflict with provider logging | Legal/trust | Audit full chain, accurate disclosures | Open - provider unknown |
| R10 | Play/payment policy violation | Removal | Review current policies and regional rules before enabling payments | Open |
| R11 | Split tunneling behaves differently per device | Silent leaks | Validate against the selected engine and Android versions | Open - enforcement not implemented |
| R12 | Server metrics are inaccurate | Misleading UI | Show only provider-supplied/reliably measured values | Mitigated: no catalog is shown without a provider |
| R13 | Draft translations are wrong | Confusing UI | Mark drafts, require fluent review before release | Open - human review needed |
| R14 | Admin UI mistaken for security | Unauthorized access | Backend role checks + audit logs; UI says it is not security | Documented, backend pending |
| R15 | Emulator/AVD tests never run | UI regressions | Add emulator or device to run instrumented tests | Open - no device available |

## Review cadence

Revisit before each phase milestone and after any provider or backend integration.
