# Kanban: notes for future changes

- Static web app served by GitHub Pages from `main` at https://hamza-1224.github.io/my-kanban/
- All app code is in `index.html` (styles + one script). `vendor/supabase.js` is supabase-js 2.118.0 (UMD). Font: `fonts/fredoka.ttf` (variable, OFL).
- Data lives in the same Supabase project and table as My Budget (`itgujuuslkymplwfxmft`, `public.docs`), under collections `kb_cards/*`, `kb_labels/*`, `kb_settings/main`. Never touch My Budget's collections (`config`, `txns`, `goals`); the store pulls and listens only to `kb_*`.
- Same origin as My Budget on github.io, so localStorage and the Supabase session are shared: keep every key prefixed `kb.` and the service-worker cache prefixed `my-kanban-`. Sign out uses `scope:"local"`.
- Card data: `{title, checklist:[{id,text,done}], start (ms), dur (min), ostart, odur, col:"todo"|"doing"|"done", pos, label, remind, ts}`. The shown column for timed cards is computed from the clock (`effCol`), ported from the Android app's rules.
- Demo: "Try the demo" uses `makeLocalStore` (`kb.demo.data`, `kb.demo.on`), never the database.
- Releasing a change: bump the version in **three places together**: `version.json`, `APP_VERSION` in `index.html`, and the `CACHE` name in `sw.js`.
- Never commit personal data or backups. Only the publishable key belongs in `config.js`. No AI calls in the app.
- iPhone app: `native/` (Capacitor 8, appId io.github.hamza1224.mykanban), Mac app: `desktop/` (Tauri 2). Both bundle `index.html` as `app.html` behind `native/loader.html` and download newer versions from the website (`kb.native.app`). Workflows build `My-Kanban.ipa` (release `iphone-app`) and `My-Kanban.dmg` (release `mac-app`) when those folders change.
- Android: `android/` is the original Kotlin app (Google Calendar sync, widget), built by `android-ci.yml`; signed releases from tags `android-v*`.
