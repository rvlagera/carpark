# CarPark: decisions for the new single repo

Written 24 Dec 2026, when `C:\MyFiles2\carpark.v3` was put back to its original layout. The new repo was created in `C:\MyFiles2\carpark` on the same day.

The fixes made on 23 Dec 2026 are described in [FIXES_DONE.md](FIXES_DONE.md). They are applied in the original folders as local commits, and the new repo has all that apply to 3.2.0.

## Decided

### The new repo

- One repo in `C:\MyFiles2\carpark`.
- It holds both the app and the backoffice, as two folders, because they share one database and are released together.
- It keeps the old commit history.
- Rommel reviewed the 23 Dec 2026 fixes and approved all six. The new repo starts with fixes 2 to 5. Fixes 1 and 6 were for 3.0 only, and 3.2.0 already handles both.
- It starts with 3.2.0 only. Seda and BLOC 50 are maintained in the old repos. Branches for 3.0 and 3.1 can be added later; this was tested.

### Customers and versions

| Customer | Version | App repo | Backoffice repo | Status |
|---|---|---|---|---|
| Seda Vertis North | 3.0 | `cp3` | `cp3_backoffice` | Live |
| BLOC 50 | 3.1 | `cp3.1` | `cp3.1_backoffice` | Live |

- Installation is done by hand. There is no CI/CD, and which build each site runs is tracked manually.
- The exact build at each site is not confirmed.

### What goes where

- New BIR requirements go only into the new version, 3.2.0. They never go into 3.0 or 3.1. Rommel codes them by hand.
- 3.0 and 3.1 get bug fixes only.
- Fixes go from the older version to the newer one, never the other way.
- For every bug, check each supported version and record which ones are affected.

### Branches, tags and customers

- One branch per supported version, for example `release/3.2`, created when that version is released. New work happens on `main`.
- A tag marks the exact code of a release, for example `3.2.0`. Tags are never moved.
- One folder per customer for config, templates and the media list. Never a branch per customer.
- Passwords stay out of git.

### Releases and installation

- Release the app and backoffice as a tested pair, built from a tag.
- Before installing, save the site's JAR, WAR, config, templates and a database backup.
- Run at least one full entry, payment and exit with devices before installing any new app build at a site.
- Update the customer list after every installation.

### Framework upgrades

- Release 3.2.0 on the current frameworks first. Upgrade afterwards, as a separate version.
- Change one thing at a time: Spring Boot, XavaPro and, only if there is a real need, Gradle.
- Do it on a temporary branch and merge it once it works.

## Still to decide

1. When to test the fixed 3.0 and 3.1 with devices and install them.
2. The GitHub name of the new repo.
3. Whether to keep `3.2.0` as the number of the BIR version.
4. Whether and when Seda moves to a newer version, and when support for 3.0 ends.

## Starting points for the new repo

The joined history has the 3.1 commits placed on top of the 3.0 commits, so one line of history covers both versions. It is saved in the bundles under `C:\MyFiles2\carpark.v3_saved\git`.

| Starting point | App (`cp3.joined.bundle`) | Backoffice (`cp3_backoffice.joined.bundle`) |
|---|---|---|
| 3.0, no code fixes | `6fdca4a` (branch `master`) | `e03fa5b` (tag `3.0.0`) |
| 3.1, no code fixes | `f572d26` (tag `3.1.0`) | `2245ba6` (tag `3.1.0`) |
| 3.0 with the fixes | `18299ca` (`release/3.0`) | `c4e36b0` (`release/3.0`) |
| 3.1 with the fixes | `e5ef963` (`release/3.1`) | `e776327` (`release/3.1`) |
| **3.2.0 start, with the 3.1 fixes** | `95aadbc` (`main`) | `7f49a77` (`main`) |

The new repo was started from the **3.2.0 start** row.

To open a bundle:

```powershell
git clone C:\MyFiles2\carpark.v3_saved\git\cp3.joined.bundle some-folder
```

In the new repo the code is in the `app` and `backoffice` folders, so the saved patches need `git am --directory=app` or `--directory=backoffice` there.

## Technical notes

### Build

- Java 17, at `C:\opt\java\java-17`. Maven on this PC uses Java 8 by default, and the backoffice does not start building with it. Set `JAVA_HOME` first.
- App: Spring Boot 3.1.5, Kotlin 1.8.22, Maven modules `core`, `pos`, `dispenser`, `scanner`, `relay`. Already uses `jakarta`.
- Backoffice: XavaPro 7.2.1, Kotlin with one Java start class. Uses `javax`. Which XavaPro version moves to `jakarta` is not confirmed.
- Building the backoffice changes the line endings of 18 `.dtd` files under `xava/dtds`. Do not commit them.

### Databases on this PC (PostgreSQL, port 5433)

| Database | Version |
|---|---|
| `car_park3` | 3.0 |
| `car_park31` | 3.1 |
| `car_park32` | 3.2.0, in the new repo. Made by Rommel as a copy of `car_park31`. The original folders do not use it. |

`cp3.1-core/config/application.yml` still points to `car_park3`. Run the 3.1 app from the project root, so that it uses `config/application.yml`.

### Schema: 3.1 compared with 3.0

- New table `payment_type`
- New columns `retail_transaction.payment_type_id` (required) and `payment_ref_no`
- New foreign key from `retail_transaction.snapshot_id` to `retail_snapshot`

Moving Seda to 3.1 or later therefore needs a migration: choose a payment type for existing transactions, and check for missing snapshots. Save every later schema change as an SQL script. Flyway was planned for this.

It is not confirmed whether the two schema files came from the live sites.

### Setting up the repo

- Write the ignore rule as `/relay/`, not `relay/`. The second form also hides the relay module's source code. `cp3` still has the second form.
- `media/` (99 MB) is not in git. Back it up and copy it to sites separately.
- Customer details are mixed in the shared files. In `cp3.1`, `template/issue_ticket.txt` is for BLOC 50, while `dispenser.txt`, the welcome display, the video and the voice prompts are Seda's.

## Still open for the live sites

- Install the new `backup_database.bat` at BLOC 50 first, then Seda. The old 3.1 script backed up `car_park3`, not `car_park31`, so check whether BLOC 50 is being backed up at all.
- Save copies of the live `config` and `template` folders from both sites.
- Fill in exact builds, install dates and terminals in the customer list.
- Check BLOC 50's grace period for each parker type. The test database has 1 minute, while the `FIX 150` and `QC SC/PWD` rates have a free tier of 15 minutes.
- Check whether BLOC 50's build includes the rate fixes of 15-16 July 2026.
- Seda's ticket says 80 for the first 3 hours and 500 overnight. Payments show 100 since October 2024, and the database has no overnight rate, so the ticket text looks out of date.

## What is saved in `C:\MyFiles2\carpark.v3_saved`

| Folder or file | Contents |
|---|---|
| `git\*.joined.bundle` | Joined history of both repos, with every branch, tag and fix |
| `git\*.original-repo.bundle` | The four original repos |
| `patches\` | Each fix as a patch file, by version |
| `archive\` | The four original folders exactly as they were before any change on 23 Dec 2026. Never commit or push from here. |
| `schema\` | Database structure of both versions |
| `CP_VERSIONING_PLAN.md`, `CUSTOMER_SITES.csv` | The earlier plan and the customer list |
| `work\`, `joined\` | The working folders used on 23 Dec 2026 |
