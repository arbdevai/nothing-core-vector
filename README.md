# Nothing Core (Vector)

Provides the missing Nothing OS framework classes and the Nothing proxy
service to every `com.nothing.*` app on a non-Nothing Android 14 phone, so
the official Nothing companion APKs stop crashing and the launcher's
double-tap-to-lock can work again.

## What it is

- **Core APK** (`com.nothing.proxy`, minSdk 33, targetSdk 34): the
  framework classes (`AppTracking`, `ConfigGrabber`, `ConfigObserver`,
  `NtFeaturesUtils`), the proxy service (`INothingService` /
  `NothingService`), and a Vector/Xposed hook (`EntryPoint`, classic API
  82) that injects a copy of the APK as
  `/system/framework/not-a-framework.jar` into each Nothing app's
  classloader.
- **Magisk module** (`nothing-core-vector`): installs the APK as a
  priv-app, the framework jar, and a privapp-permissions allowlist
  (`DEVICE_POWER`). Built by CI from `magisk/` + the release APK.

All code is original, written from the Nothing Launcher 2.5.18 dex
signatures. No community code (no NothingCore), no patched launcher APK
in this repo.

## Build

Zero local Gradle builds — everything compiles in GitHub Actions.

```sh
# first push (also publishes the v1.0.0 GitHub Release with the APK + module zip)
python3 github_pat_nothing_core.py push "Release v1.0.0"
python3 github_pat_nothing_core.py runs   # CI status
python3 github_pat_nothing_core.py logs   # full failure log if red
```

The release keystore is NOT in this repo. It is generated once
(`keystore/nothing-core-vector.keystore`, kept out of git) and its base64
+ passwords live as the GitHub secrets `KEYSTORE_BASE64`,
`KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (set via the PAT
sealed-box API).

## Install (after the module zip is delivered)

1. Vector (`zygisk_vector` v2.2) must be installed and active.
2. Magisk → Modules → Install from storage → pick the module zip.
3. Reboot.
4. Vector manager → enable "Nothing Core" for `com.nothing.launcher`,
   `com.nothing.weather` and every other Nothing app, then reboot.
5. Test: open Nothing Weather, try double-tap-to-lock.

Recovery: Magisk Safe Mode, or delete `/data/adb/modules/nothing-core-vector`
from recovery.

## Layout

- `app/` — the core APK source (Java; `app/libs/` holds the vendored
  Xposed API 82 jar, see `app/libs/README.md`).
- `magisk/` — the Magisk module template (APK + jar are copied in by CI).
- `.github/workflows/build.yml` — CI: signed APK + module zip + release.
- `docs/` — PRD and STATE (living memory for this project).
