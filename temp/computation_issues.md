# Rate Engine Review and Remediation

Date: 2026-07-15

## Scope

Reviewed the grace-period check, holiday/base pass, addon pass, parent-rate transitions, child-tier selection, schedule-boundary calculation, repository queries, database constraints, and permanent test coverage.

## High-severity issues addressed

### 1. Holiday containment query was reversed

Status: Resolved.

The repository previously selected `start_date >= reference_time AND end_date <= reference_time`, which cannot match a normal date range. It now selects holidays using:

```text
start_date <= reference_time AND end_date >= reference_time
```

Changed files:

- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/repository/HolidayRateRepository.kt`
- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/service/HolidayRateService.kt`

### 2. Duration was carried into a different parent rate

Status: Resolved.

Base, holiday, and addon services now preserve `periodDuration` only while the current parent ID and type match the immediately previous parent. A new parent always starts its child-tier duration at zero.

Changed files:

- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/service/BaseRateService.kt`
- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/service/HolidayRateService.kt`
- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/service/AddonRateService.kt`

### 3. Initial tiers could reactivate after returning to the first parent

Status: Resolved.

Each computation pass now enters a permanent Subsequent state after its first parent transition. Returning to the original parent later in the stay cannot reactivate Initial tiers. This state is tracked independently for the base/holiday pass and addon pass.

Changed file:

- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/service/ComputationService.kt`

### 4. Incomplete computation returned a partial payable fee

Status: Resolved.

The engine now fails closed with `RateComputationException` when:

- a matched holiday, base, or addon parent has no matching child tier;
- base coverage is missing at any minute;
- configured addon coverage has a gap; or
- exit time is before entry time.

Error state is checked before the `computed` flag, so a holiday-tier error cannot silently fall back to base. Parker types with no addon parents remain valid and skip the addon pass normally.

Changed files:

- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/service/ComputationService.kt`
- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/service/RateComputationException.kt`
- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/repository/AddonRateRepository.kt`
- `cp3.1-core/src/main/kotlin/dev/themobileapps/cp3/core/service/AddonRateService.kt`

## Remaining non-high issues

1. `atOnce` and `minimumParked` are stored but still not applied by computation.
2. Once any addon parent exists, continuous addon coverage is required; a gap now raises an explicit error.
3. Exit exactly at an overnight cutoff is not charged because the engine loop uses an exclusive `referenceTime < timeOfExit` condition. Business should confirm whether cutoff charging must be inclusive.
4. Parent schedules can overlap, but precedence is based on repository ordering rather than an explicit priority.
5. Tier tables have no range checks for positive intervals, valid starts/ends, or nonnegative amounts.
6. Long stays perform repeated parent and child repository queries for every charged interval.

## Verification

- Permanent unit tests cover holiday containment, duration reset, permanent Subsequent state, fail-closed errors, optional addons, weekday/weekend boundaries, and wrapped weekly periods.
- A read-only integration run against `car_park31` verified:
  - CAR `2026-07-14 08:27` to `2026-07-15 20:27` = `1220.00`, including exactly one `ON` charge.
  - MOTORCYCLE with no addon parents continues to compute its base fee normally.
- The database was not modified during remediation or verification.
