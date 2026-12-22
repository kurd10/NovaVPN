# Privacy policy - DRAFT

> **This is a draft, not legal advice.** A qualified lawyer must review it before
> publication. Bracketed placeholders must be filled by the project owner.

**Last updated:** [TBD] · **Effective date:** [TBD]

## 1. Scope

This policy describes how NovaVPN ("we", "us") handles information in the Android
application and related services. Company name, address and contact details:
[TBD].

## 2. What this build collects

The current build uses Firebase Authentication and Cloud Firestore for accounts:

- Email and password accounts: your email address and display name are processed
  by Firebase Authentication. Passwords are handled by Firebase and are never
  visible to NovaVPN's own code.
- Google sign-in: Google provides your name, email address and account identifier
  through Credential Manager, which are exchanged for a Firebase session.
- Cloud Firestore stores a public profile document keyed by your Firebase user ID:
  display name, email address and timestamps.
- Your app preferences (theme, language, split-tunneling selection, notification
  categories, selected location) are stored locally on your device.

This build has no analytics, crash reporting or advertising configured.

## 3. VPN traffic

This build does **not** create a VPN tunnel. No network traffic passes through
NovaVPN, so no traffic can be logged by it. The connection screens are simulated
and labelled as simulated.

When a real VPN provider is integrated, this section must be replaced with
accurate details about: the provider, the countries involved, what connection
events and usage totals are recorded, diagnostics, retention periods, and any
provider-side collection. We must not claim "no logs" unless the complete
service chain and provider contract substantiate it.

## 4. What NovaVPN will never treat as analytics

Browsing history, DNS query history and traffic destinations are not product
analytics and must not be collected as such.

## 5. Data planned for future versions (not collected now)

- Subscription/entitlement data from Google Play or the website payment provider.
- Device records used to enforce one active device (app-generated IDs, not
  hardware identifiers).
- Support messages you send.
- Notification tokens, if you enable notifications.
- Privacy-conscious analytics and crash diagnostics, where configured with
  appropriate controls and consent.

## 6. How data would be used

Provide and secure the service; manage accounts, devices and subscriptions;
respond to support; send announcements you control; prevent abuse; meet legal
obligations. Legal bases, sharing, international transfers and processor details
are [TBD] and require review.

## 7. Retention

Account profile data in Firestore is kept while your account exists. Account
deletion is not yet available in the app; it requires a trusted backend deletion
flow. Until then, contact [official support channel TBD] to request deletion.
Retention periods for future operational records, diagnostics and support data
are undecided and must be documented and disclosed before launch.

## 8. Your choices and rights

[Describe account deletion, marketing consent, analytics controls, access and
deletion rights per jurisdiction - requires legal input.]

## 9. Children

The service is not directed at children. [Age threshold and policy TBD.]

## 10. Security

We intend to enforce entitlements and permissions server-side and keep
credentials out of the app. No system is perfectly secure.

## 11. Changes and contact

We will update this policy when the service changes. Contact: [official email
and support channel TBD - do not publish until established].
