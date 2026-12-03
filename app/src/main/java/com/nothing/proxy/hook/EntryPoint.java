package com.nothing.proxy.hook;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;
import android.util.Log;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Vector / Xposed hook entry point (classic Xposed API 82, declared in
 * {@code assets/xposed_init}).
 *
 * Vector v2.2 (libxposed API 102) keeps compatibility with the classic
 * Xposed API, so old LSPosed modules keep working — this entry point uses
 * that classic shape ({@code IXposedHookLoadPackage}).
 *
 * For every loaded package starting with {@code com.nothing.} (except the
 * blacklist below), it:
 * <ol>
 *   <li>injects {@code /system/framework/not-a-framework.jar} into the
 *       app's classloader via {@code BaseDexClassLoader.addDexPath} — that
 *       jar is a copy of this APK, so the missing Nothing framework classes
 *       ({@code AppTracking}, {@code ConfigGrabber}, {@code ConfigObserver},
 *       {@code NtFeaturesUtils}, {@code INothingService}) become visible to
 *       the app. This is per-app dex injection, NOT the boot classpath:
 *       nothing about the boot image is touched.</li>
 *   <li>spoofs {@code Build.MANUFACTURER = "nothing"} and
 *       {@code Build.MODEL = "A065"} (Nothing Phone 2) — several Nothing
 *       apps check the device identity.</li>
 *   <li>for the launcher only, hooks
 *       {@code SimpleBroadcastReceiver.register} so receiver registration
 *       passes {@code RECEIVER_NOT_EXPORTED} on API 34 — the same fix as
 *       the launcher port's v6 smali patch, applied at runtime (the v6
 *       patch already does this, so the hook is belt-and-braces for any
 *       future unpatched launcher build).</li>
 * </ol>
 *
 * It deliberately does NOT hook the system server
 * ({@code PermissionManagerServiceImpl}) — privileged permissions are
 * granted via the privapp-permissions XML in the Magisk module instead.
 *
 * Every step is wrapped so a failure only logs: a hook must never crash the
 * app it runs in.
 */
public class EntryPoint implements IXposedHookLoadPackage {

    private static final String TAG = "NothingCore";

    /** Copy of this APK, installed by the Magisk module. */
    private static final String FRAMEWORK_JAR = "/system/framework/not-a-framework.jar";

    private static final String NOTHING_PREFIX = "com.nothing.";

    /**
     * Packages that must NOT get the framework jar injected: the service /
     * provider APKs themselves, the icon pack, and this core APK.
     * (Same list as the framework plan.)
     */
    private static final Set<String> BLACKLIST = new HashSet<>(Arrays.asList(
            "com.nothing.experimental",
            "com.nothing.icon",
            "com.nothing.appservice",
            "com.nothing.hearthstone",
            "com.nothing.cardservice",
            "com.nothing.proxy",
            "com.sunbird.apps.nothing",
            "com.nothing.wallpaper"
    ));

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        String pkg = lpparam.packageName;
        if (pkg == null || !pkg.startsWith(NOTHING_PREFIX)) {
            return;
        }
        if (BLACKLIST.contains(pkg)) {
            Log.d(TAG, "skip blacklisted package: " + pkg);
            return;
        }
        Log.d(TAG, "hooking package: " + pkg);
        injectFrameworkJar(lpparam.classLoader);
        spoofDeviceIdentity();
        if ("com.nothing.launcher".equals(pkg)) {
            hookSimpleBroadcastReceiver(lpparam.classLoader);
        }
    }

    private void injectFrameworkJar(ClassLoader classLoader) {
        try {
            // BaseDexClassLoader.addDexPath is hidden from the SDK; call it
            // via reflection. Vector relaxes hidden-API enforcement in
            // hooked processes, so this call is allowed here.
            Class<?> baseDexClassLoader =
                    Class.forName("dalvik.system.BaseDexClassLoader");
            Method addDexPath =
                    baseDexClassLoader.getMethod("addDexPath", String.class);
            addDexPath.invoke(classLoader, FRAMEWORK_JAR);
            Log.d(TAG, "injected " + FRAMEWORK_JAR);
        } catch (Throwable t) {
            Log.w(TAG, "addDexPath failed: " + t);
        }
    }

    private void spoofDeviceIdentity() {
        try {
            XposedHelpers.setStaticObjectField(Build.class, "MANUFACTURER", "nothing");
            XposedHelpers.setStaticObjectField(Build.class, "MODEL", "A065");
            Log.d(TAG, "spoofed Build MANUFACTURER=nothing MODEL=A065");
        } catch (Throwable t) {
            Log.w(TAG, "spoof Build failed: " + t);
        }
    }

    /**
     * Mirrors the launcher port's v6 smali patch for
     * {@code com.android.launcher3.util.SimpleBroadcastReceiver}: the
     * original code called {@code registerReceiver(receiver, filter)} with
     * no flags, which throws on API 34
     * ("One of RECEIVER_EXPORTED or RECEIVER_NOT_EXPORTED should be
     * specified"). The replacement builds the same IntentFilter and passes
     * {@code RECEIVER_NOT_EXPORTED} (0x4) — these are internal app
     * broadcasts (user-change listeners) that must not be exported.
     */
    private void hookSimpleBroadcastReceiver(ClassLoader classLoader) {
        try {
            XposedHelpers.findAndHookMethod(
                    "com.android.launcher3.util.SimpleBroadcastReceiver",
                    classLoader,
                    "register", Context.class, String[].class,
                    new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            Context context = (Context) param.args[0];
                            String[] actions = (String[]) param.args[1];
                            IntentFilter filter = new IntentFilter();
                            if (actions != null) {
                                for (String action : actions) {
                                    filter.addAction(action);
                                }
                            }
                            context.registerReceiver(
                                    (BroadcastReceiver) param.thisObject,
                                    filter,
                                    Context.RECEIVER_NOT_EXPORTED);
                            return null;
                        }
                    });

            XposedHelpers.findAndHookMethod(
                    "com.android.launcher3.util.SimpleBroadcastReceiver",
                    classLoader,
                    "registerPkgActions", Context.class, String.class, String[].class,
                    new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            Context context = (Context) param.args[0];
                            String pkg = (String) param.args[1];
                            String[] actions = (String[]) param.args[2];
                            IntentFilter filter = new IntentFilter();
                            if (actions != null) {
                                for (String action : actions) {
                                    filter.addAction(action);
                                }
                            }
                            filter.addDataScheme("package");
                            if (pkg != null && !pkg.isEmpty()) {
                                filter.addDataSchemeSpecificPart(pkg, 0);
                            }
                            context.registerReceiver(
                                    (BroadcastReceiver) param.thisObject,
                                    filter,
                                    Context.RECEIVER_NOT_EXPORTED);
                            return null;
                        }
                    });
            Log.d(TAG, "hooked SimpleBroadcastReceiver.register");
        } catch (Throwable t) {
            Log.w(TAG, "hook SimpleBroadcastReceiver failed: " + t);
        }
    }
}
