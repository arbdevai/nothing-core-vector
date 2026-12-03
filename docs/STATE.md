# Nothing Core (Vector) — STATE

## Current status (2026-12-03 ~13:30 WIB)

- v1.0.0 BUILT + VERIFIED. Commit `99cc39ae` ("Release v1.0.0").
- Repo: `arbdevai/nothing-core-vector` (public, main).
- CI run 47049987850: SUCCESS, all 15 steps green on the first build.
- Release v1.0.0 published with the APK + module zip.
- APK verified: `com.nothing.proxy`, minSdk 33, targetSdk 34, v2-signed,
  cert SHA-256 `c4f72324...ffa2b8`; all framework classes present with
  dex-verified signatures. Module zip verified (`unzip -t` clean, APK ==
  jar == standalone APK by SHA-256, allowlist matches the manifest).
- NOT flashed, NOT installed, NOT delivered to the user. Full evidence in
  `BUILD-REPORT.md` (work dir, not in the repo tree).
- Unverified until flashed: `deviceGoToSleep` locking the screen,
  `addDexPath` injection, Weather/Widgets/Wallpaper launching,
  feature-check behaviour change, Vector scope step.

## Decisions (with reasons)

- **Classic Xposed API 82, not libxposed API 102.** Vector v2.2 keeps
  compatibility with the classic API ("old LSPosed modules still work"),
  and API 82 is the universal standard for production modules. Neither
  `de.robv.android.xposed:api:82` nor the libxposed API is published on
  Maven Central (both verified 0 hits, 2026-12-03), so the API 82 jar is
  vendored in `app/libs/` (provenance + SHA-256 in `app/libs/README.md`).
- **NtFeaturesUtils has 9 fields, not 5.** The framework plan listed 5,
  but grepping the launcher's dex found FOUR feature names actually
  checked via `k5/a.a(String)`: `NTF_VIBRATOR_THREE_INTENSITY`,
  `NTF_APP_LOCKER`, `NTF_POP_UP_VIEW`, `NTF_SMOOTH_ANIM_LAUNCHER_FEATURE`
  (the last three live in `smali/`, classes.dex — an earlier grep of only
  `smali_classes2/` missed them). All 9 report supported. The numeric
  values are arbitrary local identifiers; only `isSupport`'s answer
  matters to callers.
- **Receiver hook uses RECEIVER_NOT_EXPORTED (0x4), not RECEIVER_EXPORTED.**
  The task/plan text says RECEIVER_EXPORTED, but the launcher port's v6
  smali patch — proven working in the field — uses 0x4, and these are
  internal broadcasts that must not be exported. The hook mirrors v6.
- **No system-server hook.** Permissions via privapp-permissions XML.
- **Keystore is per-project** (new key `nothing-core`, not the launcher
  port's key). Secrets via PAT sealed-box API (PyNaCl), never `gh` CLI
  (the user rule is PAT-only for all GitHub work).
- **Repo created with auto_init=true** so the first git-data push has a
  non-empty head to fast-forward onto (empty repos 409 on blob upload).

## Known CI failure patterns

- (none yet — first build pending)

## Unverified until flashed on the phone

- `deviceGoToSleep` actually locking the screen (DEVICE_POWER allowlist
  route is a hypothesis).
- `addDexPath` injection working in hooked processes (relies on Vector
  relaxing hidden-API enforcement in hooked processes; the call is
  try/catch-guarded and only logs on failure).
- Weather/Widgets/Wallpaper actually launching after the core is active.
- Feature checks returning `true` changing launcher behaviour
  (TransitionSmoothHelper / app locker / pop-up view paths were gated off
  by the v2 guard; they now take the "supported" path).
