# How it works

Version 0.5.0, on Light SDK v0.4.8.

## The calculation

All amounts are take-home pay; the tool does no tax calculation.

```
hourly pay, from a paycheck = take-home / hours on that paycheck
hourly pay, from a salary   = monthly take-home / (52/12 × days per week × hours per workday)
minutes of work             = price / hourly pay × 60, rounded to the nearest minute
```

- 2,200 a month, 8 hours a day, 5 days a week: 120 takes 1 day 1 h 27 min.
- 1,240 for 80 hours: 120 takes 7 h 45 min.

`WorkTime.kt` does this with exact decimals, so the largest price at the lowest pay doesn't overflow.

## Behaviour

- **A day is one workday**, as long as the hours per workday entered, not 24 hours.
- **Hourly pay shows no days.** Shifts vary in length, and the hours on a paycheck don't say how many days
  they were spread over.
- **Hourly pay is entered from a paycheck**, because people rarely know their hourly rate after tax.
- **Every settings field starts at 0** with an example under it. Save stays dimmed until all the fields for
  the chosen pay type are valid.
- **Prices** have up to nine digits and two decimals. The currency symbol and separators follow the phone's
  language; nothing is converted.
- **Numbers are typed on the tool's own pad**, so the result stays in view and Submit is always visible.
- **Pay settings are kept in the tool's private storage.** Settings that can't be read count as not set.

## Left out on purpose

History, saved purchases, comparisons and tax.
