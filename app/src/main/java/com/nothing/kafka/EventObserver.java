package com.nothing.kafka;

import android.content.Context;
import android.os.Handler;
import android.util.Log;

/**
 * Stand-in for the Nothing OS framework class
 * {@code com.nothing.kafka.EventObserver}.
 *
 * On Nothing OS this class observes system events (here: lockscreen
 * show/hide) published by Nothing's system services and forwards them to a
 * registered {@link EventCallback}. Those services do not exist on this ROM,
 * so this stub never fires a callback: the constructor only stores its
 * arguments, {@code register} only stores the callback, and
 * {@code unregister} clears it. Nothing in the stub throws or calls into
 * the system.
 *
 * Signatures verified against the Wallpaper's own dex — the only two files
 * referencing this class:
 * <ul>
 *   <li>{@code LockscreenObserver$c.a()} constructs it with
 *       {@code (Context, Handler, "lockscreen_show")}.</li>
 *   <li>{@code LockscreenObserver.d()} calls
 *       {@code register(EventCallback, true)}.</li>
 *   <li>{@code LockscreenObserver.onDestroy()} calls {@code unregister()}.</li>
 *   <li>{@code LockscreenObserver} implements {@code EventCallback} with the
 *       single method {@code updateEvent(String)} (its log line names it
 *       "EventObserver.EventCallback.updateEvent").</li>
 * </ul>
 *
 * Without this class the Wallpaper's Atmosphere live-wallpaper service dies
 * in {@code AtmosphereWallpaperService.onCreateEngine} with
 * {@code NoClassDefFoundError: EventObserver$EventCallback}, and the main
 * Wallpaper process then fails to apply a wallpaper with
 * {@code DeadObjectException} (the engine is dead). This stub lets the
 * service start; the lockscreen state is still tracked through the
 * {@code LockscreenObserver}'s own broadcast receiver
 * (SCREEN_ON/OFF, NT_USER_PRESENT).
 */
public class EventObserver {

    private static final String TAG = "NothingCore";

    /** Callback interface receiving event updates. */
    public interface EventCallback {
        void updateEvent(String event);
    }

    private final Context mContext;
    private final Handler mHandler;
    private final String mEventName;
    private EventCallback mCallback;

    public EventObserver(Context context, Handler handler, String eventName) {
        mContext = context;
        mHandler = handler;
        mEventName = eventName;
    }

    public void register(EventCallback callback, boolean flag) {
        mCallback = callback;
        Log.d(TAG, "EventObserver.register (no-op): " + mEventName);
    }

    public void unregister() {
        mCallback = null;
        Log.d(TAG, "EventObserver.unregister (no-op): " + mEventName);
    }
}
