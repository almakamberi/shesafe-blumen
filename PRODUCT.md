# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack

- Mobile client: native Android, Kotlin + Jetpack Compose. Android first; iPhone is not in v1.
- Backend: Laravel with Sanctum auth, PostgreSQL, Docker.
- Admin: Filament (team dashboard, including mentor vetting).
- Push: Firebase Cloud Messaging.
- Nearby alerts: Android Nearby Connections / Bluetooth LE. Bridgefy mesh SDK is a stretch option (commercial licence and API key).

## Users

- **The woman who may need help.** She lives in or is moving around Prishtina, Kosovo. When she feels unsafe she needs to raise an alert discreetly and quickly, often under stress: tunnel vision, little reading, poor fine motor control, and possibly someone watching her screen.
- **Helpers.** Women who opt in to receive nearby alerts on their phones. They need to understand at a glance that someone close by needs help, where she is, and either respond or decline without guilt.
- **Mentors.** Two kinds: vetted community volunteers approved by the b.lumen team in the Filament admin, and professionals from partner organisations (counsellors, NGOs, safety trainers) running scheduled sessions.
- **The b.lumen team.** They run the admin dashboard: vetting mentors and managing partners and sessions.

## Product Purpose

b.lumen ("be enlightened") is a women's safety and mentorship app for Prishtina. Its core job: a woman in danger sends a discreet alert, and nearby opted-in helper phones receive it and can respond. Around that core it offers mentor sessions, "Walk me home", fake call and circles.

Success for the hackathon (SheSafe Online, late November 2026): the demo path (Home → Countdown → Sent → Helper) works reliably on two real Android phones.

## Positioning

Help comes from women physically nearby, not only from distant contacts or a call centre. The alert travels phone-to-phone over Bluetooth / Nearby Connections, so it can reach helpers without depending on a server round trip. The same community also offers ongoing mentorship, so the app is used on ordinary days, not only in emergencies.

## Operating Context

- Trigger: a lock-screen shortcut (a Quick Settings tile is the most reliable on Android) or the in-app "Send alert" button.
- Alert flow: a 7-second countdown with "Send now" and "Cancel with PIN" (4-digit) to prevent accidental alerts → "Your alert is out", with live status (phones reached, responders on the way), "Call 112" and "I'm safe, end alert".
- Helper flow: "A woman nearby needs help" with distance and direction, then "I'm coming" / "I can't right now". A full-screen "light wave" alert offers "I'll help" / "Stop the alarm".
- Alert message fields: alert id (dedupe), rotating sender pseudonym, lat/lng, hops-left TTL, signature.
- Emergency number in Kosovo: 112.
- Screens 1–5 are designed in the "b.lumen App Screens" canvas.

## Capabilities and Constraints

Hard technical limits. Never design around these as if they were possible:
- Third-party apps cannot read the power button.
- Background voice code words are not feasible.
- iOS background BLE advertising is best-effort only (iPhone is out of v1 anyway).

Android requirements:
- Bluetooth permissions BLUETOOTH_SCAN / ADVERTISE / CONNECT (Android 12+).
- NEARBY_WIFI_DEVICES and POST_NOTIFICATIONS (Android 13+).
- Precise location.
- A foreground service typed `location|connectedDevice` (Android 14+).
- Full-screen intent permission for the helper alarm, which may need user approval on Android 14+. The fallback is a high-priority notification.

Privacy rules:
- Helpers are opt-in.
- Location is shared only during an active alert.
- The user chooses her helpers and can leave anytime.

Open decisions:
- How the alert signature works with rotating pseudonyms. One proposal: short-lived keys issued by the backend to opted-in users.
- Mesh hop count beyond 1–2 hops.
- How mentor booking works.
- What exactly "Circles" contains.

## Brand Commitments

- Name: **b.lumen** ("be enlightened").
- The app must look ordinary and discreet, not like a panic app, when the screen is visible to others.
- The app icon is discreet, and notification text is neutral and reveals nothing.
- Copy is plain and short in every language: "Send alert", "I'm safe", "Call 112". It never shames or blames.
- Languages: English (fallback), Albanian (sq), Macedonian (mk, Cyrillic), and one shared BCMS text (Latin script, ijekavian) offered as Bosnian, Croatian, Montenegrin and Serbian. Translations are machine-drafted and need a native-speaker check.
- Alarming red appears only inside the alert flow.
- Palette and logo are **not final**. The first logos were rejected and the user is choosing between 8 palettes. All colour must come from swappable design tokens defined in one place. Current placeholders: navy #0F2A4A, teal #0E9F9A, alert red #C8352D, muted #5B6B7F, line #D8E0EA, background #F3F6FA, with Public Sans as the font.
- No legal sections in docs or screens.
- Git commits use "Alma Kamberi" as the only author name.

## Evidence on Hand

- Screen designs: the "b.lumen App Screens" canvas (external to this folder).
- Team: Alma Kamberi (product), Elsa Halili (developer).
- No user testimonials, usage data, partner organisations or mentor roster exist yet. Do not fabricate them.

## Product Principles

1. **One action under stress.** Every alert-flow screen has one primary action: the biggest, the first in order, and reachable in the fewest taps.
2. **Always a way out, always the status.** Every alert can be cancelled or ended, and the system always says what is happening ("14 phones reached, 2 on the way").
3. **Discreet by default.** Nothing on screen, in notifications or on the icon gives away what the app is.
4. **She stays in control.** Helpers and location sharing are opt-in, visible and revocable, and the app always states who can see her location and when.
5. **Honest about what the phone can do.** Never fake a capability Android cannot deliver; say so instead.

## Accessibility & Inclusion

- Meet WCAG 2.2 AA.
- Text contrast is at least 4.5:1; large text and UI components at least 3:1.
- Touch targets are at least 44×44 px, and alert buttons much larger.
- Colour is never the only carrier of meaning: always add text or an icon.
- Screen orientation is never locked, every control has a screen-reader label, and focus is always visible.
- Trauma-informed design (Cornell trauma-informed computing) and design for stress (NN/g heuristics, Smashing "Designing for stress and emergency"): familiar patterns only, no hidden gestures, few words.
- The app follows the phone language or her choice in Me › Language; the calculator disguise is translated too.
