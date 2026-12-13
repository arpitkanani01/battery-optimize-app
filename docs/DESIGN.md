# Battery Coach — Design System & Layouts

Companion to `PRD-Battery-Coach.md`. This document defines the visual language and every screen layout before any code is written.

---

## 1. Design direction: "Kiln"

The app should feel like a calm instrument panel, not a generic utility. Battery drain is shown as heat: an ember color means "this is costing you," and moss means "this is fine." Warm paper and dark charcoal replace the usual cold blues and grays.

Three principles:

1. **Numbers are the hero.** Battery %, drain rate and hours left are large, in a monospaced face, so the eye lands on them first.
2. **One action per row.** Every app row has one obvious thing to do: `Fix`.
3. **Explain, never scare.** Flags use a short plain-language reason. No red alarm badges, no "Boost" language.

---

## 2. Color tokens

Light theme ("Paper") is the default. Dark theme ("Kiln at night") follows the system.

| Token | Light (Paper) | Dark (Kiln at night) | Used for |
|---|---|---|---|
| `paper` | `#F2EBDD` | `#14120F` | App background |
| `surface` | `#FBF7EF` | `#1E1B17` | Cards, sheets |
| `surfaceHigh` | `#EAE1CF` | `#2A251F` | Pressed rows, chart track |
| `ink` | `#1F1B16` | `#F2EBDD` | Primary text, big numbers |
| `inkMuted` | `#6B6257` | `#A39A8A` | Labels, captions |
| `line` | `#D9CFBD` | `#3A342C` | Dividers, outlines |
| `ember` | `#D8532E` | `#F07A52` | High drain, flagged apps, drain chart |
| `ochre` | `#C98A1B` | `#E7B04E` | Warnings, "rarely used" flags |
| `moss` | `#4F7A52` | `#8DB38A` | Healthy state, charging, checklist done |
| `plum` | `#5B4A74` | `#B9A6D6` | Secondary data series, usage bars |

Rules:
- Ember is only for cost (drain, heavy use). Never use it for buttons.
- Primary buttons use `ink` on `paper`/`surface` (inverted: paper text on ink in dark mode). This keeps the accent colors meaningful.
- Contrast: all text pairs meet WCAG AA (4.5:1). `ember` text is used only at 18sp+ or bold.

---

## 3. Typography

| Role | Face | Size / weight | Example |
|---|---|---|---|
| Display number | Monospace, tabular | 64 sp / Medium | `78%` |
| Screen title | Serif (system `FontFamily.Serif`) | 28 sp / SemiBold | "Today" |
| Section header | Serif | 18 sp / SemiBold | "Top apps" |
| Body | Sans (system) | 16 sp / Regular | "Used 3 h today" |
| Caption / reason | Sans | 13 sp / Regular, `inkMuted` | "Opened 1 time" |
| Figures in rows | Monospace | 15 sp / Medium | `2h 14m` |

The serif-plus-mono pairing gives a notebook-and-meter feel that stays readable offline with no font downloads.

---

## 4. Shape, space, motion

- Spacing scale: 4 / 8 / 12 / 16 / 24 / 32 dp. Screen side padding 20 dp.
- Corner radius: cards 20 dp, chips 999 dp (pill), buttons 14 dp.
- Cards have no shadow. A 1 dp `line` border on light, a `surfaceHigh` fill on dark.
- Motion: 220 ms ease-out for chart draw-in, 150 ms for row expansion. No bouncing.

---

## 5. Components

| Component | Spec |
|---|---|
| **BatteryHero** | Large % (mono), a horizontal segmented bar of 10 ticks, under it "Drains ~6%/h · 9 h 40 m left". Background `surface`. |
| **AppRow** | Icon 40 dp, name (body), `2h 14m` (mono, right), caption under name with the reason. A `Fix` text-button on the far right. Flagged rows get a 3 dp left stripe in `ochre` (rarely used) or `ember` (heavy background). |
| **FlagChip** | Pill, 12 sp, `ochre` or `ember` at 14% fill with matching text. Text example: "Used 3 h · opened 1×". |
| **RangeToggle** | Two-segment pill: `Today` / `7 days`. Selected segment is `ink` fill. |
| **DrainChart** | Line chart, `ember` stroke 2 dp, dotted `inkMuted` gridlines every 25%. Shaded area under the line at 12% alpha. Charging segments drawn in `moss`. |
| **ChecklistItem** | Left: status dot (moss = OK, ochre = fix suggested). Title, current value (e.g. "Screen timeout · 2 min"), trailing `Fix` or `Done`. |
| **StepCard** (Fix guide) | Numbered 1-2-3 steps with an illustration slot for the Settings screen. |
| **PermissionCard** | Icon, one-sentence "why", status pill (`Not granted` ochre / `Granted` moss), `Open settings` button. |
| **Limited-mode banner** | Full-width `surfaceHigh` strip: "Usage access is off. Battery log still works." with a link. |

---

## 6. Navigation

Bottom navigation with four tabs. Onboarding is shown once, before the tabs.

```
Onboarding (first launch only)
 └── Main (bottom bar)
      ├── Today        (Dashboard: hero + top apps + flags)
      ├── Battery log  (chart Today / 7 days, average drain)
      ├── Checklist    (battery-saving settings)
      └── Settings     (sampling, data reset, about)
           App detail is pushed from any app row (full screen, back arrow).
```

Four tabs, not five: the PRD's "Home" and "Dashboard" are merged into Today.

---

## 7. Screen layouts

Each mockup is in `docs/mockups.html` (open in a browser). Wireframes below show structure only.

### 7.1 Onboarding (3 steps, pager with dots)

```
┌──────────────────────────────┐
│  ○ ● ○                 Skip  │
│                              │
│   Usage access               │  serif title
│   "Lets Battery Coach see    │
│    which apps you open and   │
│    for how long. Nothing     │
│    leaves this phone."       │
│                              │
│  ┌────────────────────────┐  │  PermissionCard
│  │ Usage access  Not set  │  │
│  │ [ Open settings ]      │  │
│  └────────────────────────┘  │
│                              │
│  [ Continue ]               │  ink button
│  Continue without it →       │  muted text button
└──────────────────────────────┘
```

Steps: 1 Usage access (required for F2/F3) · 2 Modify system settings (optional, for brightness/timeout) · 3 Notifications (optional, shown only as "later" in MVP).

### 7.2 Today (dashboard)

```
┌──────────────────────────────┐
│ Today                 [ 7d ] │  title + RangeToggle
│ ┌──────────────────────────┐ │
│ │ 78%                      │ │  BatteryHero
│ │ ▮▮▮▮▮▮▮▮▮▯                │ │
│ │ Drains ~6%/h · 9h 40m left│ │
│ └──────────────────────────┘ │
│ Top apps · screen time proxy │
│ ▌[icon] Maps      2h 14m  Fix│  ochre stripe = rarely opened
│   Opened 1× · used 3h       │  FlagChip
│  [icon] YouTube   1h 52m  Fix│
│ ▌[icon] Social    1h 05m  Fix│  ember stripe = heavy background
│   In standby · active 40m    │
│  [icon] Mail        22m  Fix │
│ ───────────────────────────  │
│  Today · Battery log · Checklist · Settings │  bottom bar
└──────────────────────────────┘
```

Caption under the header: "Screen time is a proxy for battery use. Android does not expose exact per-app %." This is the PRD risk mitigation, shown on screen.

### 7.3 App detail

```
┌──────────────────────────────┐
│ ←  YouTube                   │
│ ┌──────────────────────────┐ │
│ │ 1h 52m today · 7d 9h 10m │ │  numbers (mono)
│ │ ▁▃▅▇▅▃▂  (bars per day)   │ │  plum bars
│ └──────────────────────────┘ │
│ Opened 14 times today        │
│ Standby bucket: Frequent     │
│                              │
│ Why it's flagged             │  section header
│ Used often; no flag.         │
│                              │
│ ┌──────────────────────────┐ │
│ │ Fix this app             │ │
│ │ 1  Tap Battery           │ │  StepCard
│ │ 2  Pick Optimized        │ │
│ │ [ Open app settings ]    │ │  ink button
│ └──────────────────────────┘ │
└──────────────────────────────┘
```

### 7.4 Battery log

```
┌──────────────────────────────┐
│ Battery log       [Today|7d] │
│ Average drain while unplugged│
│ ┌──────────────────────────┐ │
│ │ 6.1 %/h   ·  avg today   │ │  two stat tiles
│ │ 4.2 %/h   ·  7-day avg   │ │
│ └──────────────────────────┘ │
│ ┌──────────────────────────┐ │
│ │  100 ┐                   │ │  DrainChart (ember line)
│ │      ╲___                │ │  moss segments = charging
│ │          ╲____           │ │
│ │   0 ──────────────── 24h │ │
│ └──────────────────────────┘ │
│ Samples: 92 of 96 · 4 gaps   │  honesty line about gaps
└──────────────────────────────┘
```

### 7.5 Checklist

```
┌──────────────────────────────┐
│ Checklist            3 of 8  │
│ Tune these to last longer.   │
│ ● Brightness   Auto    Done  │  moss dot
│ ● Timeout      2 min   Fix   │  ochre dot → opens Display settings
│ ● Refresh rate 120 Hz  Fix   │
│ ● Location     On      Fix   │
│ ● Wi-Fi scan   On      Fix   │
│ ● Bluetooth    On      Fix   │
│ ● Vibration    On      Done  │
│ ● Battery Saver Off    Fix   │
└──────────────────────────────┘
```

"Fix" changes the setting directly when allowed (timeout, brightness via WRITE_SETTINGS); otherwise it opens the matching settings page.

### 7.6 Settings

```
┌──────────────────────────────┐
│ Settings                     │
│ Sampling                [ on ]│  15-min battery log
│ Permissions            >     │  reopens onboarding cards
│ Clear battery log      >     │  destructive, confirm sheet
│ ──────────────────────────── │
│ About                        │
│ Version 0.1 · All data on-device · No internet │
└──────────────────────────────┘
```

---

## 8. Empty and limited states

- **No usage access:** Today shows the battery hero and log chart. The top-apps area is replaced by a PermissionCard: "Turn on Usage access to see which apps drain your battery."
- **Not enough data (< 1 hour of log):** Chart shows "Keep the phone with you for an hour to see a trend."
- **Charging:** hero shows "Charging" in moss, drain text hidden.

## 9. Accessibility

- Every color signal has a text or shape companion (stripe + reason text, dot + word).
- Touch targets at least 48 dp. Font scaling up to 200 % without clipping (rows wrap, the `Fix` button stays pinned).
- The chart has a text summary for TalkBack.
