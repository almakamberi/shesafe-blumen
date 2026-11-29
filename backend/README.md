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

## Configuration

- `ADMIN_NAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`: the admin login created by `db:seed`. The values in
  `.env.example` are local test values; set your own anywhere shared.
- The admin uses the app's design (DESIGN.md, "Data Field"): black ground, white ink, one grey,
  1px hairlines instead of cards, 4px corners, Public Sans for words and JetBrains Mono for numbers
  (the same font files as the app, in `public/fonts/blumen`). The tokens are in `config/blumen.php`
  and must match the app's `Tokens.kt`; the styles are in `public/css/blumen/admin.css`, with no build step.
- Demo data (`DemoSeeder`) is synthetic: names start with "Demo", emails end in `example.test`.
  It is skipped when `APP_ENV=production`.
