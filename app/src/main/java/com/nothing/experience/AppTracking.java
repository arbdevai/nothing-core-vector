package com.nothing.experience;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

/**
 * Stand-in for the Nothing OS framework class
 * {@code com.nothing.experience.AppTracking}.
 *
 * On Nothing OS this class records product/analytics events to Nothing's
 * backend. That backend is unreachable from this ROM, so every log method
 * is a no-op returning {@code false} (the event is simply not recorded).
 *
 * Signatures verified against the launcher's own dex
 * ({@code smali_classes2/l4/a.smali} — the single file referencing this
 * class): static {@code getInstance(Context)} and virtual
 * {@code logProductEvent(String, Bundle)Z}. {@code logActivationEvent} and
 * {@code logQualityEvent} are included with the same shape for completeness;
 * nothing in the launcher calls them.
 *
 * The launcher's own dex already contains an equivalent stub (added by the
 * v11 port). A class already present in an app's own dex wins over a class
 * loaded later via {@code addDexPath}, so this copy never conflicts with
 * it — it exists for the OTHER Nothing apps (Weather, Widgets, ...) that
 * crash with {@code NoClassDefFoundError} on this class.
 */
public class AppTracking {

    private static final String TAG = "NothingCore";

    private static volatile AppTracking sInstance;

    private AppTracking() {
    }

    public static AppTracking getInstance(Context context) {
        if (sInstance == null) {
            synchronized (AppTracking.class) {
                if (sInstance == null) {
                    sInstance = new AppTracking();
                }
            }
        }
        return sInstance;
    }

    public boolean logProductEvent(String eventName, Bundle eventParams) {
        Log.d(TAG, "AppTracking.logProductEvent (no-op): " + eventName);
        return false;
    }

    public boolean logActivationEvent(String eventName, Bundle eventParams) {
        Log.d(TAG, "AppTracking.logActivationEvent (no-op): " + eventName);
        return false;
    }

    public boolean logQualityEvent(String eventName, Bundle eventParams) {
        Log.d(TAG, "AppTracking.logQualityEvent (no-op): " + eventName);
        return false;
    }
}
