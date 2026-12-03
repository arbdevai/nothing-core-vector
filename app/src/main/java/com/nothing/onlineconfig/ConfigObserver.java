package com.nothing.onlineconfig;

import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.util.Log;

import org.json.JSONArray;

/**
 * Stand-in for the Nothing OS framework class
 * {@code com.nothing.onlineconfig.ConfigObserver}.
 *
 * On Nothing OS this class observes configuration changes (via a content
 * provider) and notifies its {@link ConfigUpdater} with the fresh config.
 * There is no config provider on this ROM, so {@link #register()} and
 * {@link #unregister()} are no-ops and {@link #onChange(boolean)} simply
 * re-delivers the (empty) config.
 *
 * Signatures verified against the launcher's own dex
 * ({@code smali_classes2/l5/b.smali}): constructor
 * {@code ConfigObserver(Context, Handler, ConfigUpdater, String)}, nested
 * interface {@code ConfigUpdater} with
 * {@code updateConfig(JSONArray)}, and no-arg {@code register()} /
 * {@code unregister()}. This class is a real {@link ContentObserver}
 * subclass, as the framework class was.
 */
public class ConfigObserver extends ContentObserver {

    private static final String TAG = "NothingCore";

    /** Callback the launcher implements (via a dynamic proxy) to receive config updates. */
    public interface ConfigUpdater {
        void updateConfig(JSONArray config);
    }

    private final ConfigUpdater mUpdater;
    private final String mModule;

    public ConfigObserver(Context context, Handler handler, ConfigUpdater updater, String module) {
        super(handler);
        mUpdater = updater;
        mModule = module;
    }

    /** No-op: there is no config provider to observe on this ROM. */
    public void register() {
        Log.d(TAG, "ConfigObserver.register (no-op) module=" + mModule);
    }

    /** No-op: see {@link #register()}. */
    public void unregister() {
        Log.d(TAG, "ConfigObserver.unregister (no-op) module=" + mModule);
    }

    @Override
    public void onChange(boolean selfChange) {
        if (mUpdater != null) {
            mUpdater.updateConfig(new JSONArray());
        }
    }
}
