# Time Cost — design

Date: 2026-11-29 (revised 2026-12-10) · Status: awaiting approval

## Intent

A Light Phone III tool for the moment you're in a store or on a checkout page deciding whether
something is worth buying. You tap in the price; it tells you how much of your working time that
price costs. One quick, honest number — nothing else.

## Goals

- Price → work time, live on every key tap.
- Works for monthly-salaried and hourly-paid people, using take-home (net) pay.
- Open-to-answer in as few taps as possible once set up.

## Non-goals / anti-goals

- **No history, no saved purchases, no comparisons in v1** (see Follow-ups).
- No tax calculation of any kind: the user enters net pay.
- No network, no accounts, no server, no tracking.
- Anti-goal: anything that makes the in-store check slower than tapping a price.

## Approaches

Platform:
1. **Native Light SDK tool, fully on-device** — chosen. The only way to be a Light Phone tool;
   the maths is trivial and local.
2. Web page / hosted calculator — rejected: needs network and a browser, which a tool can't open.
3. Companion server — rejected: adds moving parts for arithmetic the phone can do.

Price entry (SDK v0.4.2, unchanged since v0.2.12: `LightTextField` is display-only and opens `LightTextInputEditor`,
a full-screen keyboard with Submit, hiding the tool's screen while typing):
1. **Number pad on the calculator screen** — chosen. Price and result stay visible; result
   updates on every tap; digits only, so no parsing ambiguity. Costs a little custom UI.
2. Standard full-screen keyboard — rejected: an extra step per check and no live result.

## Feasibility (SDK)

No permissions, no capabilities, no third-party API. Uses Compose, `LightTopBar`,
`LightText`, `lightClickable`, `LightTextField` + `LightTextInputEditor` (Settings only), and
`lightContext.dataStore` (Preferences) — all present and allowed at **v0.4.2** (latest tag, 2026-12-10;
APIs and allow-list unchanged from v0.2.12, checked via `git diff v0.2.12 v0.4.2`). v0.3–v0.4 added
tool trust/approval; sideloading with an uploaded developer key is still an allowed exception. Test deps allowed: `kotlin-test`, `kotlinx-coroutines`.

## Screens

**Calculator** (`@InitialScreen`; routes to Settings if no pay is saved)

```
  ←        Cost in time        ⚙
        € 120.00
        1 day 1 h 27 min of work
   ┌───┬───┬───┐
   │ 1 │ 2 │ 3 │
   │ 4 │ 5 │ 6 │
   │ 7 │ 8 │ 9 │
   │ . │ 0 │ ⌫ │
   └───┴───┴───┘
```

- Opens with an empty price; no result until the price is > 0.
- ⌫ deletes one character; long-press ⌫ clears (builder may drop if the kit makes it awkward).
- ⚙ in the top bar opens Settings. Returning from Settings recalculates with the new values.

**Settings** (also the first-run setup)

- Pay type: **Monthly net salary** / **Hourly net rate**
- Amount (monthly salary or hourly rate, per pay type)
- Hours per workday / shift — default 8 (monthly only since 0.4.0, see below; defines a "day" in the output; e.g. a
  nurse on 12 h shifts sets 12, so 30 h of work shows as `2 days 6 h`)
- Days per week — default 5 (monthly only; hidden for hourly)
- Save is disabled until the amount is > 0. Number fields use the standard keyboard editor.

## Maths

```
netHourly = hourlyRate                                              (hourly)
          = monthlyNet / (52/12 × daysPerWeek × hoursPerDay)        (monthly)
minutes   = round(price / netHourly × 60)      // half-up
```

Examples:
- €2,200/month, 8 h × 5 days → ≈ €12.69/h; €120 → 567 min → `1 day 1 h 27 min`.
- $17.50/h; $120 → 411 min → `6 h 51 min`.

## Output format

Since 0.4.0 (2026-12-26), hourly pay shows hours and minutes only, never days, and doesn't ask for
hours per workday: the field was only used to split hours into days, looked redundant next to the
paycheck hours, and days can't be derived from paycheck hours. The day rows below are for monthly pay.

| minutes | shown |
|---|---|
| price > 0 but rounds to 0 | `< 1 min` |
| < 60 | `45 min` |
| < 1 workday | `6 h 54 min` |
| ≥ 1 workday | `2 days 3 h 10 min` |

- A day = `hoursPerDay` hours (one workday or shift, not 24 h). `1 day` singular.
- Zero parts dropped: `1 day 2 h`, `3 h`, `2 days`.
- Followed by "of work" on the calculator screen.

## Price entry rules

- At most one `.`; at most 2 digits after it; at most 9 digits before it (further taps ignored).
- Leading `.` shows as `0.`; leading zeros collapse (`007` → `7`).
- Display adds the locale currency symbol and thousands separators (`€ 1,299.5` while typing).

## Edge cases (each gets a unit test)

- Price empty, `0`, `0.`, `0.00` → no result.
- Exactly 60 min → `1 h`; exactly one workday → `1 day`.
- hoursPerDay 7.5 and 12 (shift worker: 10 h → `10 h`, 30 h → `2 days 6 h`).
- Monthly vs hourly give the same minutes when the rates are equivalent.
- Amount 0/blank, hours per day 0 or > 24, days per week 0 or > 7 → Settings can't save.
- Missing settings → Calculator routes to Settings.
- Largest price (999,999,999.99) at the smallest rate doesn't overflow (`BigDecimal` money,
  `Long` minutes).

## Follow-ups (not in v1)

- **Running history of calculations** — considered and dropped for v1; the user is unsure it is
  practical. Track as a GitHub issue; revisit after using v1 on the phone.

## Builder's calls

- Currency symbol and grouping from the device locale; the pad always uses `.` internally.
- Settings stored in the tool's private DataStore.
- Pure `TimeCost` calculator, formatter and price-entry reducer with no SDK types, tested on the
  JVM; view models take a small `SettingsStore` interface with a fake in tests.
- Visual details follow LightOS design conventions; compare against the built-in calculator.
