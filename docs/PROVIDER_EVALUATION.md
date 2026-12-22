# Provider evaluation - Phase 0

**Status: no provider selected.** Nothing here is a claim about any vendor. Fill
this in from current written documentation and commercial terms.

## How to use

1. Shortlist candidate infrastructure/white-label providers.
2. Request current technical documentation and commercial terms.
3. Record answers in the matrix with the source document and date.
4. Only a candidate that passes technical, commercial and privacy review may
   proceed to a paid technical proof of concept.

## Comparison matrix

| # | Criterion | Why it matters | Candidate A | Candidate B | Candidate C |
|---|---|---|---|---|---|
| 1 | Consumer internet VPN support (not only business remote access) | Product is a consumer VPN | | | |
| 2 | OpenVPN protocol support | Required protocol (plan §2) | | | |
| 3 | Android SDK / supported engine integration | Needed for `VpnService` integration | | | |
| 4 | API for account/session provisioning and revocation | Backend-mediated sessions | | | |
| 5 | Server list and country coverage (25-50 target) | Locations feature | | | |
| 6 | Latency data availability and measurement method | Only show reliable values | | | |
| 7 | Server-load data availability | Only show provider-supplied values | | | |
| 8 | Concurrent-device controls (or enforceable one-device policy) | Product decision | | | |
| 9 | Free-tier economics and traffic limits | Free plan sustainability | | | |
| 10 | White-label/resale rights for our brand | Legal right to operate | | | |
| 11 | Pricing model, minimums, overage, cancellation | Cost model | | | |
| 12 | Support, SLA/uptime, incident communication | Operations | | | |
| 13 | Logging, retention, jurisdiction, subprocessors | Privacy claims and policy | | | |
| 14 | iOS support (future) | Phase 14 | | | |
| 15 | Contract allows planned countries | Launch countries | | | |

## Questions to request in writing

- Which customers use this product for consumer browsing VPNs?
- Is OpenVPN natively supported on Android, and what is the exact integration path?
- What credentials exist, where can they live, and how are they revoked?
- Are configs/sessions issued per device? How is one device enforced?
- What data does the provider collect, where is it stored, for how long, and who accesses it?
- What are the traffic limits, fair-use rules and overage charges for free users?
- What is the uptime commitment and maintenance policy?
- Are latency and load values measured by the provider? How?
- What are all fees: setup, minimum commitment, bandwidth, support, exit?
- Is white-label resale explicitly permitted in all launch countries?

## Go/no-go gate (Phase 0 acceptance)

- [ ] At least one provider passes technical, commercial and privacy review.
- [ ] OpenVPN Android integration is documented and approved.
- [ ] Costs and service limitations are understood.
- [ ] A technical proof of concept is scoped before commitment.
- [ ] Legal/privacy review of the contract is complete.

No production VPN implementation should begin before this gate passes.
