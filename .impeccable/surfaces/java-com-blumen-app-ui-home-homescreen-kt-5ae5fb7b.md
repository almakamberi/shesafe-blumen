---
version: 1
slug: "java-com-blumen-app-ui-home-homescreen-kt-5ae5fb7b"
primary_target: "app/src/main/java/com/blumen/app/ui/home/HomeScreen.kt"
related_targets: []
---

# Home (Android, Operate)

## Scope
Home screen of the b.lumen Android app (Kotlin + Compose). Mode: Operate. Build path: code-led. Chosen sketch: .impeccable/mocks/decision/lead-datafield.html.

## Job
A woman in Prishtina opens Home on an ordinary evening. One tap starts an alert (7 s countdown, cancel with PIN); Home must read as a calm tech app on a shared screen. Also shows helper status, next mentor session, Walk me home, Fake call.

## Confirmed decisions
- Discreet mode toggle: Send alert becomes an ordinary first list row.
- Helper status line on Home with Pause.
- Bottom nav: Home, Mentors, Circles, Me.
- All copy English.
- No flashing / full-frame inversion (WCAG 2.3.1); slow drift, static under Remove animations.
- Helper count: backend estimate refreshed every few minutes (open: confirm with Elsa).

## States
Bluetooth off (field flat + Turn on Bluetooth), zero helpers ("No helpers nearby yet"), helping paused, no upcoming session (row hidden), 1.3x font scale (field shrinks first), discreet mode.

## Direction contract
THESIS: Safety drawn as a live signal: the women nearby rendered as a calm field of hairline bars, refusing the category default of a red SOS disc on a pastel card stack.
OWN-WORLD: Pure black ground, white ink, one grey (#8A8A8A) for secondary; hairline bars and one sine curve; monospace only for measurements (counts, metres, times); Public Sans for words; square-ish 4 dp corners; hairline #2A2A2A rules between rows; red exists only after the countdown starts.
STORY: She sees how many helpers are around her, trusts the network is live, knows the one white bar sends an alert with 7 s to cancel, and reaches her mentor session or tools in one tap.
FIRST VIEWPORT: Top: greeting. Upper third: the data field band (~250 dp) with the helper count large in mono at top-left and a mono readout (Bluetooth, nearest, location) along its base. Thumb zone: full-width white Send alert slab ~104 dp. Below: helper status line with Pause, then hairline list rows (session, Walk me home, Fake call), Material navigation bar.
FORM: Data Field (ikeda-datamatics), bolder re-roll 1, lead by deal order; seed:7ea5bad920854dd4. Signature move: the helper network drawn as a slow-drifting barcode field whose density follows the helper count.
FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
