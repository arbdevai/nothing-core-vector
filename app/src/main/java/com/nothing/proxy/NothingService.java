package com.nothing.proxy;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import java.lang.reflect.Method;

/**
 * The Nothing proxy service ({@code com.nothing.proxy.NothingService}).
 *
 * The launcher binds it with the intent action
 * {@code com.nothing.proxy.bind_nothing_service} (see the launcher's
 * {@code NothingOSCore}, {@code j5/a.smali}) and uses it for
 * double-tap-to-lock (via {@code deviceGoToSleep}) and for checking /
 * uninstalling system apps.
 *
 * This service is a real, local implementation — no server is involved:
 * <ul>
 *   <li>{@code deviceGoToSleep} turns the screen off via the hidden
 *       {@code PowerManager.goToSleep(long)} (called via reflection, since
 *       the method is hidden from the SDK). It needs the
 *       {@code DEVICE_POWER} permission (signature|privileged), granted by
 *       the privapp-permissions XML because this APK runs as a priv-app.
 *       Whether it actually locks the screen on this ROM is UNVERIFIED
 *       until tested on the phone.</li>
 *   <li>{@code isUninstallableSystemApp} returns {@code false} — no system
 *       app is reported uninstallable through this path.</li>
 *   <li>{@code uninstallSystemApp} is a no-op.</li>
 * </ul>
 */
public class NothingService extends Service {

    private static final String TAG = "NothingCore";

    private final INothingService.Stub mBinder = new INothingService.Stub() {
        @Override
        public void deviceGoToSleep(long time) {
            NothingService.this.deviceGoToSleep(time);
        }

        @Override
        public boolean isUninstallableSystemApp(String packageName) {
            return false;
        }

        @Override
        public void uninstallSystemApp(String packageName, int flags) {
            Log.d(TAG, "uninstallSystemApp (no-op): " + packageName);
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        Log.d(TAG, "NothingService.onBind: " + intent);
        return mBinder;
    }

    private void deviceGoToSleep(long time) {
        try {
            PowerManager powerManager =
                    (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (powerManager == null) {
                Log.w(TAG, "deviceGoToSleep: no PowerManager");
                return;
            }
            // PowerManager.goToSleep(long) is hidden from the SDK; call it
            // via reflection. This process runs as a privileged system app,
            // which is exempt from hidden-API enforcement.
            Method goToSleep = PowerManager.class.getMethod("goToSleep", long.class);
            goToSleep.invoke(powerManager, time);
            Log.d(TAG, "deviceGoToSleep: screen off");
        } catch (Exception e) {
            Log.w(TAG, "deviceGoToSleep failed: " + e);
        }
    }
}
