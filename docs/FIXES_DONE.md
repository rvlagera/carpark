# Fixes made on 23 Dec 2026, for review

**Status on 24 Dec 2026:** all six approved. Applied as local commits in the original folders in `C:\MyFiles2\carpark.v3`, and already part of 3.2.0 in this repo. Not installed at any site and not tested with devices. Unit tests were added where noted.

| Repo | Commits, in order |
|---|---|
| `cp3` | `102a8bd` (fix 1), `1507453` (fix 6), `8d0e380` (fix 5) |
| `cp3_backoffice` | `a016258` (fix 4) |
| `cp3.1` | `3a17427` (fix 3), `471884d` (fix 2), `a36a16f` (fix 5) |
| `cp3.1_backoffice` | `3cbbec6` (fix 4) |

Each fix is saved as a patch in `C:\MyFiles2\carpark.v3_saved\patches\<version>\<project>`. The patches were tested: applied to the original code, they give exactly the fixed code.

| # | Fix | Seda 3.0 | BLOC 50 3.1 | Decision |
|---|---|---|---|---|
| 1 | Seconds start another paid hour | `7c4c7f2` | Not needed | yes|
| 2 | Free period ends up to a minute early | Not needed | `24ebe1a` |yes |
| 3 | All-week flat rate charged twice | Not needed | `39961fc` | yes|
| 4 | Reports can be downloaded without login | `c4e36b0` | `e776327` | yes|
| 5 | Backup says "completed" when it failed | `18299ca` | `e5ef963` | yes|
| 6 | Failed POS login shows no reason | `32edb76` | Already there | yes|

The commit IDs in this second table are the ones in the joined bundles.

## 1. Seconds start another paid hour (3.0, app)

- **Problem:** entry and payment times include seconds, so paying a few seconds after a full hour started another hour.
- **Change:** fees and the parking duration use the hours and minutes printed on the ticket. The grace period still uses the actual time, so no fee is higher than before.
- **File:** `cp3-core` `ComputationService.kt`
- **Test added:** `ComputationServiceTest.kt`
- **Review:** this lowers some fees at Seda. Confirm that this is the intended rule.
- **Patch:** `3.0\cp\0001`

## 2. Free period ends up to a minute early (3.1, app)

- **Problem:** times were saved without seconds, so 10:00:50 to 10:16:10 counted as 16 minutes instead of 15.
- **Change:** entry, payment and exit times are saved with seconds. The grace period and the time allowed for leaving after payment use the actual time. Fees still use hours and minutes, so no fee is higher than before.
- **Files:** `ComputationService.kt`, `IssueCardService.kt`, `PosService.kt`, `DispenserController.kt`, `IssueTicketController.kt`, `PaymentController.kt`, `ScanTicketController.kt`, `ScannerController.kt`
- **Test added:** `HourlyRateComputationTest.kt`
- **Review:** install the POS, dispenser and exit scanner together. An old POS or scanner cannot compute a fee for a ticket from a new dispenser within the same minute.
- **Patch:** `3.1\cp\0002`

## 3. All-week flat rate charged twice (3.1, app)

- **Problem:** a rate covering the whole week, such as `FIX 150`, was charged again when a stay crossed Saturday midnight: 300 instead of 150. This started with the period boundary fix of 15 July 2026.
- **Change:** a rate with no gap in the week runs for seven days from the reference time, as in 3.0. Rates with real cutoffs are unchanged.
- **File:** `cp3.1-core` `ComputationUtilityService.kt`
- **Tests added:** `ComputationUtilityServiceTest.kt`, `FlatRateComputationTest.kt`
- **Review:** this overcharges customers wherever the July 2026 build is installed. Check which build BLOC 50 has.
- **Patch:** `3.1\cp\0001`

## 4. Reports can be downloaded without login (3.0 and 3.1, backoffice)

- **Problem:** the `/DownloadGeneratedFile` address gave out any file on the computer to anyone who could reach the backoffice, without a login.
- **Change:** it now needs a signed-in session and serves only files directly inside the generated reports folder. The report actions no longer send the folder path.
- **Files, 3.0:** `DownloadGeneratedFile.kt`, `Common.kt` and the 2 BIR report actions
- **Files, 3.1:** `DownloadGeneratedFile.kt`, `Common.kt` and 11 report actions
- **Test added:** `DownloadGeneratedFileTest.kt`
- **Review:** open and download every report after applying it. On 3.0 running on Linux, reports move from the home folder to a `GeneratedReports` folder. Windows is unchanged.
- **Patches:** `3.0\cp_backoffice\0001`, `3.1\cp_backoffice\0001`

## 5. Backup says "completed" when it failed (3.0 and 3.1, app)

- **Problem:** Backup Database in the POS always said "Database backup completed", even when the script failed. With a real database it could also lock the POS window, because nothing read the long `pg_dump` log. A missing script locked the window too.
- **Change:** the POS reads the whole log, checks the script's exit code, and shows the saved file or the error.
- **Files:** `SupervisorController.kt`, new `DatabaseBackupService.kt`
- **Test added:** `DatabaseBackupServiceTest.kt`
- **Review:** it needs the new `backup_database.bat` described below, which returns an error code when it fails.
- **Patches:** `3.0\cp\0003`, `3.1\cp\0003`

## 6. Failed POS login shows no reason (3.0, app)

- **Problem:** a failed login printed the reason only in the console, so the cashier saw nothing.
- **Change:** a message shows the reason: wrong username or password, cashier not in the open shift, or a terminal problem. Same change as in 3.1.
- **File:** `cp3-pos` `LoginController.kt`
- **Patch:** `3.0\cp\0002`

## Small changes that are still in the original folders

These four commits were made before the repos were joined. They are already on GitHub in the original repos and do not change the program's logic.

| Repo | Commit | Change |
|---|---|---|
| `cp3` | `c4abd6d` | Added `template/issue_ticket.txt` to git and ignored `media/` |
| `cp3` | `6fdca4a` | `backup_database.bat` saves each backup to a new dated file and reports failures |
| `cp3.1` | `1b49132` | Added the 5 relay source files that an ignore rule was hiding from git |
| `cp3.1` | `d4d3cd4` | `backup_database.bat` backs up `car_park31` instead of `car_park3`, to a new dated file, and reports failures |

## Changes made only for 3.2.0

Saved in `patches\main`. They only change the version number, the titles on screen and the database name (`car_park32`).

## Device test checklists

- Seda 3.0.1: https://claude.ai/artifact/4C4gce5Qpk7ZgcAdG5cx69
- BLOC 50 3.1.1: https://claude.ai/artifact/RhHifz3UvEiAc5Bh5XZ6FT

## How to apply one fix from its patch

This is already done in the original folders. If a fix ever has to be applied again, run this in the project folder, for example `cp3`:

```powershell
git am --keep-cr C:\MyFiles2\carpark.v3_saved\patches\3.0\cp\0001-Ignore-seconds-when-computing-parking-fees.patch
```

If a patch does not apply because an earlier one was skipped, run `git am --abort` and apply it with `git am --3way`.
