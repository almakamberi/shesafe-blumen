---
name: b.lumen
description: Women's safety and mentorship for Prishtina, drawn as a calm live signal on a black field.
world: "ikeda-datamatics"
colors:
  ground: "#000000"
  ink: "#FFFFFF"
  ink-muted: "#8A8A8A"
  rule: "#2A2A2A"
  raised: "#111111"
  alert: "#FF3B30"
typography:
  title-large:
    fontFamily: "Public Sans, sans-serif"
    fontSize: "26sp"
    fontWeight: 700
    lineHeight: "32sp"
    letterSpacing: "-0.01em"
  headline-small:
    fontFamily: "Public Sans, sans-serif"
    fontSize: "22sp"
    fontWeight: 600
    lineHeight: "28sp"
  title-medium:
    fontFamily: "Public Sans, sans-serif"
    fontSize: "16sp"
    fontWeight: 500
    lineHeight: "22sp"
  body-large:
    fontFamily: "Public Sans, sans-serif"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "24sp"
  body-medium:
    fontFamily: "Public Sans, sans-serif"
    fontSize: "14sp"
    fontWeight: 400
    lineHeight: "20sp"
  body-small:
    fontFamily: "Public Sans, sans-serif"
    fontSize: "13sp"
    fontWeight: 400
    lineHeight: "18sp"
  label-large:
    fontFamily: "Public Sans, sans-serif"
    fontSize: "14sp"
    fontWeight: 600
    lineHeight: "20sp"
  label-medium:
    fontFamily: "Public Sans, sans-serif"
    fontSize: "12sp"
    fontWeight: 600
    lineHeight: "16sp"
  measure-hero:
    fontFamily: "JetBrains Mono, monospace"
    fontSize: "56sp"
    fontWeight: 500
    lineHeight: "56sp"
    fontFeature: "tnum"
  measure-row:
    fontFamily: "JetBrains Mono, monospace"
    fontSize: "13sp"
    fontWeight: 400
    lineHeight: "18sp"
    fontFeature: "tnum"
  measure-readout:
    fontFamily: "JetBrains Mono, monospace"
    fontSize: "12sp"
    fontWeight: 400
    lineHeight: "16sp"
    fontFeature: "tnum"
rounded:
  corner: "4dp"
spacing:
  inline: "8dp"
  inner: "12dp"
  gap: "14dp"
  gutter: "16dp"
  icon-slot: "24dp"
  row-height: "56dp"
  send-height: "104dp"
  field-height-compact: "168dp"
  field-height: "250dp"
components:
  send-alert-slab:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.ground}"
    typography: "{typography.title-large}"
    rounded: "{rounded.corner}"
    padding: "0 22dp"
    height: "{spacing.send-height}"
    width: "100%"
  list-row:
    backgroundColor: "{colors.ground}"
    textColor: "{colors.ink}"
    typography: "{typography.title-medium}"
    padding: "8dp 0"
    height: "{spacing.row-height}"
    width: "100%"
  list-row-leading:
    textColor: "{colors.ink}"
    size: "{spacing.icon-slot}"
  text-button:
    textColor: "{colors.ink}"
    typography: "{typography.label-large}"
    padding: "0 0 0 12dp"
    height: "48dp"
  outlined-button:
    textColor: "{colors.ink}"
    typography: "{typography.label-large}"
    height: "48dp"
  nav-item-selected:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.ground}"
  nav-item:
    textColor: "{colors.ink-muted}"
  data-field:
    backgroundColor: "{colors.ground}"
    textColor: "{colors.ink}"
    height: "{spacing.field-height}"
    width: "100%"
---

# Design System: b.lumen

## Overview

**Creative North Star: "The Live Signal"**

b.lumen draws safety as an instrument reading, not as an emergency poster. The women nearby appear as a calm field of hairline bars on pure black, a single sine running through them, the count set large in a measuring face. Everything else is white ink on black, one grey for secondary text, and hairline rules that divide without boxing. The category default (a red SOS disc on a pastel card stack) is the confirmed anti-reference.

The world is dark by its own logic: evening use, a shared screen, a woman who must not look like she is using a safety app. Density is low and vertical: a greeting, the field band, one heavy white slab, a status line, then hairline list rows. Weight is spent once per screen, on the single action that matters.

Red does not exist until an alert is underway. Motion is slow enough to read as ambient (one pass per minute) and never flashes; with the system's Remove animations setting the field holds still. The palette is a placeholder: every value lives in `Tokens.kt` (`BlumenColors`) and is meant to be swapped there without touching screens.

**Key Characteristics:**
- Pure black ground, white ink, one muted grey, hairline rules.
- The helper network as a drifting hairline bar field with one sine; density follows the count.
- Monospace with tabular figures for measurements and instrument readouts; Public Sans for words.
- Square-ish 4dp corners everywhere a shape is drawn.
- Flat: no shadows, no cards; rules and the single white slab carry structure.
- Alert red is reserved for the alert flow; Home never shows it.

## Colors

A monochrome instrument palette with one reserved signal color; all values are placeholders owned by `Tokens.kt`.

### Primary
- **Signal White** (`ink`): all primary text, icons, the sine and bars of the data field, and the fill of the one primary action (the Send alert slab, the selected navigation indicator). White as a fill means "this is the action".

### Neutral
- **Pure Black** (`ground`): the only background. Also the text color on white fills.
- **Instrument Grey** (`ink-muted`): secondary text, supporting lines in rows, readouts, chevrons, unselected navigation, the outlined button's stroke. 6.1:1 on black, so it is legal for body text, never for decoration alone.
- **Hairline** (`rule`): 1dp dividers above and below the data field, between list rows, above the navigation bar. Decorative only; it never carries meaning.
- **Raised Black** (`raised`): sheets and dialogs (mapped to `surfaceVariant` / `surfaceContainerHigh`). Defined but not yet exercised on a shipped screen.

### Tertiary
- **Alert Red** (`alert`): the alert flow only, from the countdown onward (mapped to Material `error`). Never on Home, never as decoration, never as a hint of urgency before an alert exists.

### Named Rules
**The Red Is An Event Rule.** Alert red appears only after the countdown starts. If a screen is not part of an active alert, it contains no red.

**The One Swap Rule.** Colors are referenced through `BlumenColors` and the Material scheme in `Theme.kt`, never as literals in screens. The final palette replaces values in one file.

**The Dynamic Color Off Rule.** Dynamic Color stays disabled; the chosen palette always wins over wallpaper-derived color.

## Typography

**Body Font:** Public Sans (400/500/600/700, bundled)
**Mono Font:** JetBrains Mono (400/500, bundled; placeholder measuring face)

**Character:** A plain, civic grotesque for every word, set against a measuring mono for every number. The pairing reads as a calm instrument: words explain, mono reports.

### Hierarchy
- **Title Large** (700, 26sp / 32sp, -0.01em): the Send alert label only. The heaviest word on screen.
- **Headline Small** (600, 22sp / 28sp): screen headings (the greeting, "Me"). Marked as a semantic heading.
- **Title Medium** (500, 16sp / 22sp): list row headlines, toggle titles. Field state messages ("Bluetooth is off", "No helpers nearby yet") use it enlarged to 18sp / 24sp, still lighter than the slab.
- **Body Large** (400, 16sp / 24sp): status lines such as "You're helping nearby".
- **Body Medium** (400, 14sp / 20sp): supporting lines in rows and the slab's "Tap · 7 s to cancel".
- **Body Small** (400, 13sp / 18sp): the caption under the helper count.
- **Label Large** (600, 14sp / 20sp): text and outlined buttons (Pause / Resume, Turn on Bluetooth).
- **Measure Hero** (mono 500, 56sp / 56sp, tabular): the helper count in the field.
- **Measure Row** (mono 400, 13sp / 18sp, tabular): a time inside a row's supporting line, applied as a span so "18:30" is mono while " · Video · 45 min" stays Public Sans.
- **Measure Readout** (mono 400, 12sp / 16sp, tabular, grey): the instrument readout line under the field.

### Named Rules
**The Mono Reports Rule.** Mono is for measurements (counts, metres, times) and the instrument readout line that reports machine state. Headlines, buttons, row titles and prose are always Public Sans. When a measurement sits inside a sentence, only the measurement span is mono.

**The Tabular Rule.** Every mono style sets `tnum`, so counts update in place without reflow.

**The One Heavy Word Rule.** Bold 26sp belongs to the primary action alone; nothing else on a screen may match its weight.

## Layout

A single scrolling column with a 16dp side gutter and a 14dp gap between blocks. The first viewport stacks: greeting (16dp top padding), the data field band (250dp, bounded by hairlines, readout 8dp beneath), the full-width Send alert slab (104dp, in thumb reach), the helper status line, then hairline list rows. A Material navigation bar sits below a hairline.

List rows follow Material list rhythm: min 56dp, 8dp vertical padding, a 24dp leading icon slot, 16dp to the label, so every headline starts on one line. The chevron closes the row.

Right edges align on the gutter: the slab, the rules, the Pause button (zero end padding) and the chevron tip (glyph offset +8dp out of its inset box).

The field's height follows its state. With Bluetooth on it is a fixed 250dp band; with Bluetooth off there is nothing to draw, so it hugs its message and the Turn on Bluetooth button (12dp between them, 16dp below the button). Large text is designed for, not tolerated: at font scale 1.3 or more the field gives up height first (to 168dp), readouts wrap in a flow row (16dp horizontal, 4dp vertical), and the field's figure is measured so bars and sine clear it. Touch targets are at least 48dp.

## Elevation & Depth

Flat. There are no shadows and no cards; depth is conveyed by contrast alone. Hairline rules divide, the white slab is the only filled plane on Home, and `raised` (one step off black) is reserved for sheets and dialogs. Nothing is backed by an opaque box to separate it from the field: the bars give way instead.

### Named Rules
**The No Card Rule.** Content sits directly on black between hairlines. Grouping comes from rules and spacing, never from boxed, shadowed containers.

## Shapes

One corner value (4dp) for every Material shape size (extraSmall to large), so buttons, slabs, fields and dialogs share a square-ish silhouette. Lines are hairlines: 1dp rules, 1-3dp bars, a 1.2dp sine stroke. The data field has no frame of its own; a vertical fade makes the bars read as a band, not a box.

## Components

### Buttons
Few, and weighted by role.
- **Shape:** square-ish (4dp).
- **Primary (Send alert slab):** white fill, black text, full width, 104dp tall, 22dp horizontal padding; "Send alert" in Title Large over "Tap · 7 s to cancel" in Body Medium. One per screen.
- **Outlined:** recovery actions inside a state (Turn on Bluetooth), Label Large, grey stroke, min 48dp tall.
- **Text:** Label Large in white, min 48dp, 12dp start padding and none at the end so it meets the right gutter; for in-line toggles (Pause / Resume).

### Lists
- **Row:** min 56dp, 8dp vertical padding, 16dp between slots; a 24dp leading slot holding a 22dp outlined icon (Event, Walk, Call, NotificationsActive); Title Medium headline; optional grey Body Medium supporting line, with any time span in Measure Row; grey chevron offset +8dp to the edge; hairline below. The whole row is the button, and icons carry no semantics of their own.

### Navigation
- **Navigation bar:** black container under a hairline; selected item shows a white indicator with a black icon and white label; unselected items are grey. Four destinations: Home, Mentors, Circles, Me.

### Data Field (signature)
The nearby helper network drawn as a field of hairline bars with one sine curve.
- **Density** follows the count: 24 bars plus 4 per helper, capped at 160; bar widths 1-3dp, opacity 0.55-1.0, deterministic per count (no reshuffle).
- **Motion:** linear drift, one full pass per 60 s, restarting seamlessly. Never flashes, never inverts the frame. With the system's Remove animations setting (animator scale 0) the field holds still at a fixed phase.
- **Figure clearance:** the count (Measure Hero) and its grey Body Small caption sit top-left (14dp top, 12dp end padding). Their size is measured; bars under the figure start below it and fade in, and the sine's midline is pushed below it. There is no opaque backing.
- **States:** zero helpers shows "No helpers nearby yet" (18sp Title Medium) and dims the whole field, bars and sine together, to 22%. Bluetooth off draws nothing; the band hugs "Bluetooth is off" and the outlined Turn on Bluetooth button.
- **Readout:** a flow row of grey Measure Readout items under the bottom rule: "Bluetooth on" (omitted when off, since the field already says so), "Nearest N m" (only when known), and "Location shared only in an alert".
- **Semantics:** decorative Canvas; the parent column carries one merged content description stating the count and radius, or the state.

### Discreet Mode
A user setting that removes the Send alert slab and inserts "Send alert" as the first ordinary list row (NotificationsActive icon, cancel line as supporting text), so Home reads as a plain app on a shared screen.

## Do's and Don'ts

### Do:
- **Do** take every color from `BlumenColors`; the palette is a placeholder and must stay swappable in one file.
- **Do** keep the Send alert slab white on black, full width, 104dp, and the only Title Large on screen.
- **Do** set counts, distances and times in mono with tabular figures, as a span when they sit inside a sentence.
- **Do** divide content with 1dp `rule` hairlines on pure black.
- **Do** keep list rows on the 24dp icon slot and 16dp gap so headlines share one start line.
- **Do** keep field motion at one pass per 60 s and hold it still under Remove animations.
- **Do** shrink the data field first when text scales up, and keep targets at least 48dp.

### Don't:
- **Don't** show alert red anywhere outside the active alert flow.
- **Don't** flash, pulse, or invert the full frame (WCAG 2.3.1).
- **Don't** wrap content in shadowed cards or add elevation shadows.
- **Don't** back text over the field with an opaque box; let the bars clear it.
- **Don't** set headlines, buttons or row titles in mono.
- **Don't** draw shapes with radii other than 4dp; platform controls such as the Switch keep their native form.
- **Don't** let Dynamic Color override the palette.
