# Nothing Core (Vector) — PRD

## What it is

A Magisk module + privileged APK that provides the missing Nothing OS
framework classes and the Nothing proxy service to every `com.nothing.*`
app on a non-Nothing Android 14 phone (Redmi 9C, LineageOS 21), so the
official Nothing companion APKs stop crashing and the launcher's
double-tap-to-lock can work again.

## Problem

The ported Nothing Launcher 2.5.18 (v11) runs, but the official companion
APKs installed next to it crash on launch: Nothing Weather dies with
`NoClassDefFoundError: com.nothing.experience.AppTracking` — the same
missing framework class as launcher crash #13. The launcher survived only
because a stub of that class was baked into its own dex; the companion
APKs are separate apps without the stub. They expect the Nothing OS
framework to exist in the system; on LineageOS it does not.

## Solution

One small core, built from the launcher's own dex signatures (original
code, no community code):

- **Core APK** (`com.nothing.proxy`, minSdk 33, targetSdk 34) containing:
  - `com.nothing.experience.AppTracking` — singleton, log methods no-op.
  - `com.nothing.onlineconfig.ConfigGrabber` — `grabConfig()` returns an
    empty `JSONArray` (no reachable config server; empty is correct).
  - `com.nothing.onlineconfig.ConfigObserver` — real `ContentObserver`
    subclass, `register()`/`unregister()` no-ops.
  - `com.nothing.NtFeaturesUtils` — 9 feature ids, `isSupport` true for all.
  - `com.nothing.proxy.INothingService` + `NothingService` — Binder
    interface (transact 1/2/3) and a real service; `deviceGoToSleep` via
    `PowerManager.goToSleep`.
  - `com.nothing.proxy.hook.EntryPoint` — Vector/Xposed hook (classic API
    82) that injects the framework jar into every `com.nothing.*` app,
    spoofs `Build` identity, and applies the receiver fix at runtime.
- **Magisk module** (`nothing-core-vector`): installs the APK as a
  priv-app, a copy as `/system/framework/not-a-framework.jar`, and a
  privapp-permissions allowlist (`DEVICE_POWER`).

## Scope (v1.0.0 — this build)

- Step 1 of the framework plan ONLY: the core APK + module zip.
- Vector (not LSPosed) is the hook framework; it is already installed on
  the phone (zygisk_vector v2.2, API 102).
- NO system-server hook (permissions via allowlist XML instead).
- NO companion APK installs, NO launcher changes, NO phone changes in
  this build. The module zip is handed to the parent for verification and
  user go-ahead before delivery.

## Out of scope / cannot be fixed

- Remote config values (server), real analytics, Nothing camera (HAL).
- `deviceGoToSleep` actually locking the screen — implemented, UNVERIFIED
  until tested on the phone (allowlist route is a hypothesis).
- Font installation (separate step), hearthstone/smartcenter APKs.

## Constraints (non-negotiable)

- Original code only. No NothingCore or other community code. Method
  names, signatures and transact codes are facts from the launcher's own
  dex.
- GitHub via `custom.github-pat` only — never the GitHub MCP connector.
- Zero local Gradle builds — GitHub Actions CI only.
- Build only: do not install, flash, or modify anything on the phone.
- Do not deliver the module zip to the user; hand it to the parent.

## Verification (before handover)

- CI green for the full build (APK + module zip).
- Module zip: `unzip -t` clean, all files present.
- Core APK: package `com.nothing.proxy`, minSdk 33, targetSdk 34, signed
  (cert SHA-256 reported), framework classes present in the dex.
- Framework jar contains the same framework classes.
- Privapp-permissions XML covers every signature|privileged permission in
  the APK manifest.
- Build report at `BUILD-REPORT.md` (repo root of the work dir, not in the
  pushed tree).
