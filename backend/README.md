# b.lumen backend

Laravel 12 + Sanctum + PostgreSQL, with the internal **Operate** admin (Filament 4) at `/admin`.
The Android app lives in `../app` and is not part of this folder.

## Run it

You need Docker. From this `backend/` folder:

```sh
cp .env.example .env              # local test values, including the admin login
docker compose up -d --build      # app on http://localhost:8080, Postgres in a volume
docker compose exec app php artisan migrate --seed
```

Open <http://localhost:8080/admin> and sign in with `ADMIN_EMAIL` / `ADMIN_PASSWORD` from your `.env`.
The first start generates `APP_KEY` and publishes Filament's assets for you.

To start again from an empty database: `docker compose exec app php artisan migrate:fresh --seed`.

## Tests

```sh
docker compose exec app php artisan test
```

Tests use an in-memory SQLite database, so they also run with a local PHP 8.2+ (`php artisan test`).

## What is in the admin

| Section | Resource | Notes |
| --- | --- | --- |
| Dashboard | Stats | Mentors waiting for vetting, sessions this week, active alerts, opted-in helpers |
| Community | Users | Women using the app. Helper opt-in and paused flags (she controls both in the app) |
| Community | Circles | Name, owner, members |
| Mentoring | Mentors | Volunteer or professional. Approve / reject with a note; pending count in the menu |
| Mentoring | Sessions | Mentor, user, start, video or in person, duration, status |
| Mentoring | Partners | Partner organisations that professional mentors belong to |
| Safety | Alerts | Read-only log: alert ID, rotating pseudonym, start/end, phones reached, responders |

### Privacy rules built in

- Team members sign in as **admins** (`admins` table, `admin` guard). App users (`users`) cannot open `/admin`.
- Alerts have no link to the sender's account, only a rotating pseudonym.
- A location is stored only while an alert is active. Ending or expiring an alert deletes it
  (model hook, plus a Postgres `CHECK` constraint). The admin never shows coordinates.
- Alert red is used only for active alerts.

## API for the Android app

Base URL: `http://<this computer>:8080/api`. Send `Accept: application/json`. On a phone, use the
computer's Wi-Fi address (the emulator can use `http://10.0.2.2:8080`), not `localhost`.

| Call | Body | Returns |
| --- | --- | --- |
| `POST /login` | `email`, `password`, `device_name` | `token` for `Authorization: Bearer <token>` |
| `POST /logout` | | Revokes this token |
| `GET /user` | | `id`, `name`, `helper_opt_in`, `is_paused` |
| `POST /alerts` | `sender_pseudonym`, `latitude`, `longitude`, optional `alert_uid` (UUID from the phone) and `phones_reached` | 201, the alert, and a one-off `control_token` |
| `PATCH /alerts/{alert_uid}` | any of `phones_reached`, `responders_count`, `latitude` + `longitude` | The alert. Counts only go up. 409 once ended |
| `POST /alerts/{alert_uid}/end` | | The alert, `status: ended`. Deletes the location. Safe to repeat |

- Changing an alert needs the header `X-Alert-Token: <control_token>`, so only the phone that sent it
  can update or end it (403 otherwise). Keep the token only for the life of the alert.
- Responses never include coordinates; `location_stored` says whether one is held.
- The alert is not linked to the signed-in account. The token only proves a real app user is sending.
- An active alert with no update for `ALERT_EXPIRE_MINUTES` (default 60) is marked expired and its
  location deleted. The `scheduler` service in docker compose runs this every minute, so the phone
  should send an update at least that often while the alert is live.
- Demo users (`demo.user…@example.test` in Users) sign in with the factory password `password`.
- The alert itself still goes phone to phone. If the server can't be reached, the nearby alert is
  unaffected; the app can retry the report later.

## Put it online (free: Render + Neon)

The web service runs on Render's free plan from `render.yaml` (repo root) and `Dockerfile.prod`.
The database is Neon's free Postgres, because Render's free Postgres is deleted after 30 days.

1. **Neon** (neon.com): create a free project and copy its connection string
   (`postgresql://…?sslmode=require`).
2. **Render** (render.com): New → Blueprint, pick this GitHub repository. Render reads `render.yaml`
   and asks for the values marked `sync: false`:
   - `DB_URL`: the Neon connection string.
   - `ADMIN_EMAIL`, `ADMIN_PASSWORD`: the admin login. Use a new, strong password, not the local test one.
3. Deploy. Each start runs migrations and creates or updates the admin login. Then open
   `https://<your-service>.onrender.com/admin`.
4. Optional: set `BLUMEN_DEMO_DATA=true` before the first deploy to fill the empty database with the
   synthetic demo data. Demo users sign in to the API with the password `password`, so leave it off
   for anything beyond a demo.

Free-plan limits to know:
- The service sleeps after 15 minutes without requests, and the next request takes about a minute.
  While it sleeps, the expiry job doesn't run; it catches up as soon as the service wakes. A free
  uptime pinger hitting `/up` every 10 minutes keeps it awake (one service fits in the 750 free hours).
- Nothing written to the container's disk survives a restart; everything lives in Postgres.
- Render deploys what is on GitHub (the `main` branch by default), so merge and push before deploying.

## Languages

The admin and the API speak English, Albanian (`sq`), Macedonian (`mk`, Cyrillic) and BCMS:
one shared Latin, ijekavian text served for Bosnian (`bs`), Croatian (`hr`), Serbian (`sr_Latn`)
and Montenegrin (`cnr`). English is the fallback.

- **Switching:** the user menu (top right) lists every language in its own name; the choice is saved
  on the admin (`admins.locale`). The sign-in page has the same links and otherwise follows the browser.
- **API:** messages and validation errors follow the app's `Accept-Language` header.
- **Our strings:** edit the table in `lang/translations.py`, then run `python lang/translations.py`
  to rewrite `lang/*.json`. Code keeps English text in `__('…')`, and field, column and filter labels
  are translated automatically. A test fails if any string is missing in a language.
- **Validation:** `lang/{sq,mk,bs}/validation.php` cover the rules we use; hr, sr_Latn and cnr read `bs`.
- **Filament's own strings** ship with Filament for sq, mk, bs, hr and sr_Latn; `cnr` uses `bs`.
- Names, pseudonyms and other data are never translated.
- The translations were written without a native-speaker review. Please have each one checked.

## Configuration

- `ADMIN_NAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`: the admin login created by `db:seed`. The values in
  `.env.example` are local test values; set your own anywhere shared.
- The admin uses the app's design (DESIGN.md, "Data Field"): black ground, white ink, one grey,
  1px hairlines instead of cards, 4px corners, Public Sans for words and JetBrains Mono for numbers
  (the same font files as the app, in `public/fonts/blumen`). The tokens are in `config/blumen.php`
  and must match the app's `Tokens.kt`; the styles are in `public/css/blumen/admin.css`, with no build step.
- Demo data (`DemoSeeder`) is synthetic: names start with "Demo", emails end in `example.test`.
  It is skipped when `APP_ENV=production`.
