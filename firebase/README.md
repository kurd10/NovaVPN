# Firebase backend workspace

Project: **novavpn-15922**

## Contents

- `firestore.rules` - draft security rules for the data model in plan §3.4.
  They are not deployed yet (the Firestore database is pending).

## Current state

- Android apps `com.novavpn` and `com.novavpn.debug` are registered.
- `app/google-services.json` is present.
- Email/password and Google authentication are enabled.
- The default Firestore database exists in `europe-west3` and
  `firestore.rules` is deployed.

## Useful commands

```powershell
firebase firestore:databases:list --project novavpn-15922
firebase deploy --only firestore:rules --project novavpn-15922
firebase deploy --only auth --project novavpn-15922
```

Rules tests require the Firebase emulator suite. Ask before downloading it.
