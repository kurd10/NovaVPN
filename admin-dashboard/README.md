# NovaVPN Admin Dashboard (front-end shell)

A dependency-free static front-end for the Phase 9 admin dashboard modules:
Overview, Users, Subscriptions, Servers, Plans, Announcements, Notifications,
Support, Analytics, Settings and Audit logs.

## Run it

Open `index.html` in a browser, or serve the folder:

```powershell
npx serve admin-dashboard   # or any static file server
```

## Important limitations

- **No backend is connected and no records are shown.** Every module renders an
  empty state; metrics say "Not available".
- There is **no Firebase connection** in the dashboard yet.
- The role selector (Super admin / Support / Read-only) only previews hidden
  controls in the browser. **It is not security.** Real role checks must be
  enforced by the backend and Firestore rules.
- Announcement drafts live in the browser session only; nothing is published.
- Prices, plan benefits and server metrics are intentionally absent because
  they are unconfirmed product decisions or provider-supplied values.

## Files

- `index.html` - layout and module navigation
- `styles.css` - responsive styling, light/dark via `prefers-color-scheme`
- `app.js` - empty-state rendering, session-only draft handling and UI-only role gating

