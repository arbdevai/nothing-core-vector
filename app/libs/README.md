# XposedBridgeApi-82.jar — vendored compile-time dependency

## What it is

The classic Xposed framework API (API level 82): the public interfaces and
helpers a module compiles against (`IXposedHookLoadPackage`, `XposedBridge`,
`XposedHelpers`, `XC_MethodHook`, `XC_MethodReplacement`, `XC_LoadPackage`,
...). It is `compileOnly` — the Vector/LSPosed framework provides these
classes at runtime in every hooked process, so the jar is NOT packaged into
the APK.

## Why vendored

The artifact (`de.robv.android.xposed:api:82`) is not published on Maven
Central (verified 2026-12-03: the coordinates 404 on repo.maven.apache.org
and return 0 hits on the Central search API), and the modern libxposed API
is not on Central either. Vendoring the jar is the standard practice for
Xposed modules (upstream projects keep it as `app/libs/api-82.jar`).

## Provenance and verification

- Source: the official XposedBridge API 82 build, mirrored at
  https://github.com/bywhat/XposedBridgeApi (`XposedBridgeAPI-82.jar`,
  master branch). The mirror only redistributes rovo89's original jars.
- Downloaded 2026-12-03. SHA-256:
  `f48c635f1c7469fdec0e00ad2ea0b7a6b2f5b55065784a35b7ca3a84615e8e25`
- Verified on download: a real ZIP/JAR (25,478 bytes, 45 entries, dated
  2016-04-15 — the original API 82 build date), containing ONLY the
  `de.robv.android.xposed.*`, `de.robv.android.xposed.callbacks.*`,
  `de.robv.android.xposed.services.*`, `android.app.AndroidAppHelper` and
  `android.content.res.XResources*` classes. No other packages, no
  `com.nothing.*` classes, nothing executable beyond the API stubs.
- Key classes confirmed present: `IXposedHookLoadPackage`,
  `XC_LoadPackage$LoadPackageParam`, `XposedBridge`, `XposedHelpers`,
  `XC_MethodHook`, `XC_MethodReplacement`.
