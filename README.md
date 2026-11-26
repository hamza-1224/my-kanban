# Kanban

A kawaii kanban board (To do, Doing, Done) that runs on iPhone, Mac and the web from one codebase. Cards with a time move between columns by themselves as the clock runs, you can type dates straight into a title, and everything syncs between devices in real time and works offline.

**[Open the live app →](https://hamza-1224.github.io/my-kanban/)** and tap **Try the demo** to play with sample data. No account needed; the demo stays in your browser and never touches the database.

<p>
  <img src="docs/screenshots/board.png" width="200" alt="The board on a phone: To do, Doing and Done, with an overdue card glowing red and a running card glowing in its label colour">
  <img src="docs/screenshots/natural-dates.png" width="200" alt="Typing 'Lunch with Riya tomorrow 13:00' finds the time automatically">
  <img src="docs/screenshots/edit.png" width="200" alt="Editing a card: label, checklist and time">
  <img src="docs/screenshots/overdue.png" width="200" alt="An overdue card: complete it or snooze it">
</p>

## Features

- **Clock-driven columns.** A card with a time sits in To do until it starts, moves to Doing while it's on, and glows red back in To do if it runs past without being finished.
- **Dates in plain words.** "Lunch tomorrow 13:00", "call mum at 5pm", "gym next monday", "report in 2 days", "dentist 3 dec": the date is found as you type and taken out of the title when you save.
- **Drag and drop.** Hold a card (or drag it with a mouse) to move it between columns. Moving a timed card shifts its time to match, and dragging it back to To do restores the original.
- **Overdue cards** open a Complete / Snooze choice: 30 minutes, 1 hour, 3 hours or tomorrow, rounded to the hour.
- **Labels and checklists.** Drag a label dot onto a card to tag it; rename and recolour labels with Google Calendar's palette. Cards show their first three checklist items and progress.
- **Done clears itself** every night.
- **Offline first.** Changes save on the device straight away and sync when you're back online; Supabase Realtime pushes changes from your other devices.
- **iPhone and Mac apps** that update themselves from the website, with no reinstall for normal releases.

## How it works

### The pieces

<p><img src="docs/diagrams/arch.png" alt="Architecture: on the device, the board screen saves changes to a local copy and an outbox; the outbox uploads to Supabase through sign-in and row-level security into the docs table; Realtime sends changes back to your other devices"></p>

Every change is saved on the device first, so the board responds instantly and works offline. The outbox uploads it to Supabase when there's a connection. Supabase only accepts rows that belong to the signed-in user, then Realtime tells your other devices to update.

### What happens when you move a card

<p><img src="docs/diagrams/seq.png" alt="Sequence: you drag a card on the iPhone; it saves locally and queues the change; online, it uploads to Supabase, row-level security checks it, and Realtime updates the Mac; offline, it waits in the outbox"></p>

### How new versions reach every device

<p><img src="docs/diagrams/updates.png" alt="Updates: the main branch publishes to GitHub Pages; the website loads from there with an offline copy; the iPhone and Mac apps check version.json and download the newer index.html, falling back to their built-in copy if it fails to start"></p>

The diagrams are drawn from the Mermaid sources in [`docs/diagrams/`](docs/diagrams/).



- **One codebase.** The app is a single `index.html` (HTML, CSS and vanilla JavaScript, no framework or build step). The iPhone and Mac apps are thin native shells that bundle a copy of it.
- **Data model.** Cards, labels and settings are JSON documents in one Postgres table, `docs (user_id, coll, id, data jsonb)`, under the `kb_cards`, `kb_labels` and `kb_settings` collections. The same table and account serve my [My Budget](https://github.com/hamza-1224/my-budget) app; each app reads only its own collections.
- **Card rules.** Which column a timed card shows in is computed from its start time, duration and the clock, never stored, so every device agrees. A timer wakes the board at the next start or end.
- **Sync layer.** Writes go to a local cache and an outbox in `localStorage` first, then flush to Supabase; failed writes wait for the connection to come back.
- **Updates.** `version.json` is compared with the running version; open copies show "Update ready". The native shells fetch the new `index.html` from the website and keep it for the next launch, falling back to their built-in copy if an update ever fails to start.

## Background

The board started as a native Android app with Google Calendar sync. This version rebuilds its card rules and design for iPhone and Mac, with cloud sync in place of Calendar sync.

## Privacy and security

- **No data in this repository.** Boards live in Supabase, protected by row-level security: the policies in [`schema.sql`](schema.sql) only let a signed-in user read or change their own rows.
- **No secrets in the code.** `config.js` holds only the Supabase URL and the *publishable* key, which is designed to be public and can't read anything without a valid sign-in. Sign-ups are disabled, so the app is single-user.
- **The demo is isolated.** It uses a separate in-browser store with sample data and makes no requests to the database.
- **No AI or analytics** in the app.

## Tech stack

| Part | Technology |
| --- | --- |
| App | HTML, CSS, vanilla JavaScript (single file), hand-drawn SVG mascot and icons, Fredoka font |
| Data and auth | Supabase (Postgres, row-level security, Realtime, email/password auth) via supabase-js |
| Hosting | GitHub Pages, service worker for offline use |
| iPhone app | Capacitor 8 (Swift Package Manager), installed with AltStore |
| Mac app | Tauri 2 (Rust), universal binary for Apple Silicon and Intel |
| Builds | GitHub Actions: `.ipa` and `.dmg` on macOS runners |

## Project layout

```
index.html              the app: markup, styles and script
sw.js                   offline support (service worker)
version.json            current version, used for update checks
config.js               Supabase URL and publishable key
schema.sql              database table, security policies and realtime setup
vendor/supabase.js      supabase-js (UMD build)
fonts/                  Fredoka (SIL Open Font License)
native/                 iPhone app (Capacitor) and the shared loader
desktop/                Mac app (Tauri)
.github/workflows/      builds for the iPhone and Mac apps
docs/screenshots/       images used in this README (demo data)
```

## Run your own copy

1. Fork this repository and enable GitHub Pages (Settings → Pages → deploy from `main`, root folder).
2. Create a free [Supabase](https://supabase.com) project, open the SQL Editor and run [`schema.sql`](schema.sql).
3. In Supabase, go to Authentication: create your user, then turn off "Allow new users to sign up".
4. Put your project URL and publishable key in `config.js`, and your Pages address in `REMOTE` in `index.html`.

To release a change, bump the version in `version.json`, `APP_VERSION` in `index.html` and the cache name in `sw.js` together. See [`native/README.md`](native/README.md) and [`desktop/README.md`](desktop/README.md) for the iPhone and Mac apps.

<p><img src="docs/screenshots/desktop.png" alt="The board on a wide screen, with the three columns side by side"></p>

## License

GPL v3. See [LICENSE](LICENSE). Fredoka is under the SIL Open Font License ([fonts/OFL.txt](fonts/OFL.txt)).

## Author

Built by [@hamza-1224](https://github.com/hamza-1224).
