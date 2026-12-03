package com.nothing.onlineconfig;

import android.content.Context;

import org.json.JSONArray;

/**
 * Stand-in for the Nothing OS framework class
 * {@code com.nothing.onlineconfig.ConfigGrabber}.
 *
 * On Nothing OS this class fetches remote configuration (JSON) for a module
 * from Nothing's server. That server is unreachable from this ROM, so
 * {@link #grabConfig()} returns an empty {@link JSONArray} — the correct
 * local answer. Callers fall back to their own defaults (for example the
 * launcher uses its built-in 24dp gesture height).
 *
 * Signatures verified against the launcher's own dex
 * ({@code smali_classes2/l5/a.smali}): constructor
 * {@code ConfigGrabber(Context, String)} and {@code grabConfig()JSONArray}.
 */
public class ConfigGrabber {

    private final Context mContext;
    private final String mModule;

    public ConfigGrabber(Context context, String module) {
        mContext = context;
        mModule = module;
    }

    /**
     * Returns the remote config for {@code mModule} as a JSON array.
     * Always empty on this ROM: there is no reachable config server.
     */
    public JSONArray grabConfig() {
        return new JSONArray();
    }
}
