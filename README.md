# b.lumen

**b.lumen** ("be enlightened") is a women's safety and mentorship app for Prishtina, Kosovo. It is our entry for the SheSafe Online hackathon (November 2026).

A woman who feels unsafe sends a discreet alert. Nearby women who have opted in as helpers get it on their phones, phone to phone over Bluetooth, and can respond. The app is also used on ordinary days: mentor sessions with vetted volunteers and professionals, Walk me home, a fake call, and circles of people she trusts.

**Team:** Alma Kamberi (product) and Elsa Halili (development).

## What's in this repository

| Path | What it is |
|---|---|
| `app/` | Android app, Kotlin and Jetpack Compose |
| `backend/` | Laravel 12 API with the Filament admin dashboard for the team. See [backend/README.md](backend/README.md) |
| [PRODUCT.md](PRODUCT.md) | Product context: users, purpose, constraints, open decisions |
| [DESIGN.md](DESIGN.md) | Design system for the app: colours, type, components, rules |
| `.impeccable/` | Design records: the design system data and the Home screen brief |

## How it works

- **Trigger:** the in-app **Send alert** button, or a lock-screen shortcut (a Quick Settings tile is planned). A 7-second countdown with a PIN to cancel prevents accidental alerts.
- **Reach:** the alert travels to nearby helper phones over Android Nearby Connections / Bluetooth LE. Each alert message carries an alert ID, a rotating sender pseudonym, location, a hops-left count and a signature.
- **Privacy:** helpers opt in and can pause anytime. Her location is shared **only during an active alert**, and the backend deletes it when the alert ends.
- **Discreet by design:** a plain app icon, neutral notification text, a black-and-white Home that reads like an ordinary app, and an optional Discreet Home mode that turns Send alert into a normal list row.
- **Calculator disguise:** in **Me → Look like a calculator**, the app's icon and name change to "Calculator" and it opens as a working calculator. Typing the 4-digit PIN and pressing **=** opens b.lumen. While disguised, b.lumen screens are hidden from recent-app previews and screenshots. In Settings › Apps it is still listed as b.lumen.

What the phone can't do is part of the design: third-party apps can't read the power button, and background voice code words aren't feasible on Android.

## Run the Android app

You need JDK 17 or newer, the Android SDK (platform 35) and an Android phone with USB debugging on (Android 8.0 or newer).

```sh
./gradlew installDebug
```

On Windows use `gradlew.bat installDebug`. Android Studio works too: open the repository root.

Create a `local.properties` file with `sdk.dir=<path to your Android SDK>` if Android Studio hasn't made one.

### Demo states (debug builds only)

Launch Home in a given state, or open a given tab:

```sh
adb shell am start -n com.blumen.app/.MainActivity --es demo empty
adb shell am start -n com.blumen.app/.MainActivity --es tab mentors
```

- `demo`: `typical`, `empty` (no helpers nearby), `bt_off`, `paused`, `discreet`
- `tab`: `home`, `mentors`, `circles`, `me`

All people, mentors and circles in the app are synthetic demo data.

### Alert log server (debug builds only)

When an alert goes out, the app also reports it to the backend so the team sees it in the admin under **Alerts**: Active with phones reached and responders, then Ended (which deletes the stored location). This is only the team's log. The nearby alert never waits for the server, and if the server can't be reached the app retries quietly and shows nothing.

With the backend running, add to `local.properties`:

```properties
# A seeded demo user (Users in the admin); the factory password is "password".
blumen.demoEmail=demo.user123@example.test
# Only for a real phone: the computer's Wi-Fi address. The emulator default is http://10.0.2.2:8080.
blumen.apiBaseUrl=http://192.168.1.10:8080
```

Plain HTTP is allowed in debug builds only (`app/src/debug/res/xml/network_security_config.xml`). Release builds have no server address or sign-in yet, so they report nothing. The server copy uses the alert's own ID and a per-alert pseudonym, not her account. Without location permission the report uses a demo point in central Prishtina; to use the device's location for testing, run `adb shell pm grant com.blumen.app android.permission.ACCESS_FINE_LOCATION`.

## Run the admin dashboard

You need Docker. The short version, from `backend/`:

```sh
cp .env.example .env
docker compose up -d --build
docker compose exec app php artisan migrate --seed
```

Then open <http://localhost:8080/admin>. The full guide, the admin login settings and the privacy rules are in [backend/README.md](backend/README.md).

The values in `backend/.env.example` are local test values. Set your own before deploying anywhere shared.

## Status

| Area | State |
|---|---|
| Home | Done: helper field, Send alert, helper status, discreet mode |
| Mentors, Circles, Me | Done, with in-memory demo data |
| Countdown → Sent | Done: 7-second countdown with PIN cancel, Sent with Call 112 and PIN to end (reach and responders are a scripted demo) |
| Calculator disguise | Done: launcher icon and name swap, working calculator, PIN + = to open |
| Safe online (Home) | Done: tell my circles (demo, nothing is sent yet), privacy check-up, online harassment help: screenshots as evidence, block and report steps for Instagram, TikTok, Facebook & Messenger, WhatsApp, Snapchat and X, Kosovo help numbers, mentors for online harassment |
| Helper alert (receiving side) | Next |
| Nearby alerts over Bluetooth | Not started |
| App ↔ backend API | Alerts are reported to the admin's alert log (debug builds, demo sign-in). Everything else still uses local demo data |
| Admin dashboard | Done: users, mentors and vetting, sessions, partners, circles, alert log |

Open decisions are tracked in [PRODUCT.md](PRODUCT.md). Among them:

- how the helper count and nearest distance are computed
- how alert signatures work with rotating pseudonyms
- what Circles contain beyond the first version

The colour palette and logo are **not final**. All app colours live in one file, `app/src/main/java/com/blumen/app/ui/theme/Tokens.kt`, so the chosen palette swaps in there. The admin's colours are in `backend/config/blumen.php`.

## Design and accessibility

The app follows WCAG 2.2 AA and trauma-informed design:

- one primary action per screen
- plain language, in English, Albanian, Macedonian and BCMS (Bosnian, Croatian, Montenegrin, Serbian)
- touch targets of at least 48 dp
- no flashing
- no alarming red outside the alert flow
- copy that never shames or blames

The rules are written down in [DESIGN.md](DESIGN.md).
