# Cost model

**No budget is set.** Numbers must come from provider quotations and expected
usage; this document only defines the inputs and formulas.

## Cost categories

| Category | Inputs | Formula / notes |
|---|---|---|
| VPN provider | Peak concurrent sessions, average traffic per user, provider per-GB or per-user rate, minimum commitment, overage rate | `max(minimum_commitment, peak_bandwidth_cost + session_fees) + overage` |
| Backend | MAU, Firestore reads/writes, functions invocations, storage, egress | Firebase pricing at the projected volumes |
| Google Play | Developer account fee, billing fee percentage | Fixed + percentage of Play revenue |
| Website | Domain, hosting, payment provider fees, TLS | Annual fixed + transaction percentage |
| Admin dashboard | Development, hosting, maintenance | One-off + monthly |
| Support | Staff hours, helpdesk, WhatsApp operations | `tickets_per_month * avg_minutes * hourly_rate` |
| Legal/privacy | Company setup, contracts, policy review, DPA reviews | One-off + recurring |
| QA/security | Devices, security review, monitoring tools | One-off + recurring |
| Marketing | Store assets, campaigns, user acquisition | Variable - `CAC * new_users` |
| Contingency | All of the above | Percentage reserve for price changes, spikes, incidents |

## Required inputs (from the owner)

- Expected monthly active users and growth curve.
- Percentage free vs paid.
- Average traffic per user and peak concurrent sessions.
- Countries/server locations required.
- Provider billing method and overage rates.
- Support workload and target operating margin.

## Sustainability warning

"Unlimited free data" can create substantial provider costs. Free-tier limits
must be modeled against provider capacity and fair-use terms before any promise
is made.

## Revenue model (to be confirmed)

```text
monthly_revenue = weekly_subs*weekly_price + monthly_subs*monthly_price
                + yearly_subs/12*yearly_price + website_revenue
monthly_profit  = monthly_revenue - monthly_costs
```

Prices and plan benefits are open decisions (plan §11).
