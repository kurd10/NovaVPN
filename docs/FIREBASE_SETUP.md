# Firebase setup

Project: **novavpn-15922** (owner: muhamadahmed666@gmail.com)

## Completed in this workspace

- Android apps registered in the project:
  - `com.novavpn` - "NovaVPN Android"
  - `com.novavpn.debug` - "NovaVPN Android Debug"
- `app/google-services.json` downloaded through the Firebase CLI.
- `google-services` Gradle plugin applied; Firebase BoM, Auth, Firestore,
  Credential Manager and Google ID dependencies added.
- Authentication providers **Email/Password** and **Google** enabled via
  `firebase deploy --only auth` (see the `auth` block in `firebase.json`).
- Debug SHA-1 registered on the debug Android app.
- Google Sign-in implemented with Credential Manager using the generated
  `default_web_client_id`.
- `.firebaserc` / `firebase.json` link this workspace to the project.
- **Cloud Firestore database** created in `europe-west3` (Frankfurt, standard
  edition) and the security rules from `firebase/firestore.rules` deployed.

## Pending

- **Release SHA-1/SHA-256**: add them after a release keystore exists.
- **Site/legal details**: support email, privacy-policy URL, OAuth consent
  screen details. The OAuth brand currently uses the owner account email as
  support email - change it in the Google Cloud console if desired.
- **App Check / FCM / Crashlytics / Analytics**: not configured; not requested.
- **Device verification**: email/password and Google sign-in are implemented
  but could not be run because no emulator/device is available here.
- **Rules emulator tests**: pending approval to download the Firebase emulator.

## Security notes

- Client IDs and the Firebase API key in `google-services.json` are public
  identifiers, not secrets. They rely on Google's app/SHA restrictions.
- No service-account key or admin credential is stored in the app.
- Firestore rules default to deny; clients cannot write subscription, device
  or audit records.

## Verification

```powershell
firebase apps:list --project novavpn-15922
firebase apps:android:sha:list <debugAppId> --project novavpn-15922
firebase firestore:databases:list --project novavpn-15922
gradle :app:assembleDevDebug
```
