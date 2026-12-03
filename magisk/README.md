# Nothing Core (Vector) — Magisk module v1.0.3

Provides the missing Nothing OS framework classes and the Nothing proxy
service to every `com.nothing.*` app on the phone, so the official Nothing
companion APKs (Weather, Widgets, Wallpaper, CardService) stop crashing
with `NoClassDefFoundError: com.nothing.experience.AppTracking` and the
launcher's double-tap-to-lock can work again.

## How it works

Two pieces, both installed systemlessly by this module:

1. **Core APK as a privileged system app**
   (`system/priv-app/NothingCore/NothingCore.apk`, package
   `com.nothing.proxy`). It hosts the `NothingService`
   (`com.nothing.proxy.bind_nothing_service`: `deviceGoToSleep`,
   `isUninstallableSystemApp`, `uninstallSystemApp`) and the framework
   classes. As a priv-app it is exempt from hidden-API enforcement and is
   granted `DEVICE_POWER` via the allowlist below.

2. **Framework jar** (`system/framework/not-a-framework.jar` — a copy of
   the same APK). The Vector hook (`com.nothing.proxy.hook.EntryPoint`,
   classic Xposed API 82) injects this jar into every `com.nothing.*`
   app's classloader with `BaseDexClassLoader.addDexPath` at package load,
   so `AppTracking`, `ConfigGrabber`, `ConfigObserver`, `NtFeaturesUtils`,
   `EventObserver`, `NtWindowManager` and `INothingService` become visible to those apps. This is per-app
   dex injection — the boot classpath and boot image are untouched.

The hook also spoofs `Build.MANUFACTURER=nothing` / `Build.MODEL=A065`
for Nothing apps, and applies the launcher's receiver-registration fix
(`RECEIVER_NOT_EXPORTED`) at runtime. It deliberately does NOT hook the
system server — privileged permissions come from the allowlist instead.

## Contents

- `system/priv-app/NothingCore/NothingCore.apk` — the core APK
- `system/framework/not-a-framework.jar` — copy of the same APK
- `system/etc/permissions/privapp-permissions-com.nothing.proxy.xml` —
  allowlist with `DEVICE_POWER` for `com.nothing.proxy`
- `module.prop`, `META-INF/` (standard Magisk installer), `customize.sh`

No `post-fs-data.sh` / `service.sh` — no boot scripts are needed.

## Install

1. The **Vector** Magisk module (`zygisk_vector` v2.2) must already be
   installed and active.
2. In the Magisk app: Modules → Install from storage → pick this zip.
3. Reboot.
4. In the **Vector manager** app: enable the "Nothing Core" module for
   `com.nothing.launcher`, `com.nothing.weather` and every other Nothing
   app you use (scope), then reboot again.
5. Test: open Nothing Weather (it used to crash on launch), check
   double-tap-to-lock on the launcher home screen.

## If it bootloops

The module is **systemless** — `/system` itself is untouched, so this is
not a brick. Recover one of these ways:

- **Magisk Safe Mode:** reboot and hold Volume Down during boot (Magisk
  disables all modules), then open the Magisk app and remove this module.
- **Recovery (TWRP / adb):** delete the module folder:
  `rm -rf /data/adb/modules/nothing-core-vector` (in TWRP: Advanced →
  File Manager, or via `adb shell` while in recovery), then reboot.

## What is still NOT guaranteed

- **Double-tap-to-lock** (`deviceGoToSleep` via `PowerManager.goToSleep`)
  is implemented but UNVERIFIED until tested on the phone — the
  `DEVICE_POWER` allowlist route is a hypothesis, not a proven fact.
- **Remote config** (Nothing's server values) stays empty — the launcher
  and apps use their own defaults. **Analytics** stays a no-op.
- The framework classes are stand-ins written from the launcher's own
  dex signatures; they are not Nothing's original code.
