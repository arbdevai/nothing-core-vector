package com.nothing;

/**
 * Stand-in for the Nothing OS framework class
 * {@code com.nothing.NtFeaturesUtils}.
 *
 * Feature gate: the launcher (and other Nothing apps) look up a feature by
 * NAME via reflection (a static {@code int} field of that name) and then
 * call {@link #isSupport(int...)} with the value.
 *
 * The numeric values are local identifiers only — the launcher never uses
 * them for anything except passing them back to {@code isSupport} — so any
 * distinct values work. The five values documented in the framework plan
 * are kept; the four names the launcher itself checks (found by grepping
 * its dex for {@code NTF_*} strings used with {@code k5/a.a(String)}) are
 * given distinct values.
 *
 * Every listed feature reports supported ({@code true}). This re-opens the
 * features the launcher port's v2 guard had switched off
 * ({@code k5/a.a} returning {@code false} when the class was missing):
 * vibrator three-intensity, app locker, pop-up view, smooth-anim launcher,
 * double-tap power, battery saver, screenshot sound, screen on/off
 * animation and navbar switch.
 */
public class NtFeaturesUtils {

    // Names checked by the launcher itself (dex-verified, 2026-12-03).
    public static final int NTF_VIBRATOR_THREE_INTENSITY = 10;
    public static final int NTF_APP_LOCKER = 11;
    public static final int NTF_POP_UP_VIEW = 12;
    public static final int NTF_SMOOTH_ANIM_LAUNCHER_FEATURE = 13;

    // Feature ids from the framework plan (other Nothing apps check these).
    public static final int NTF_SCREENSHOT_SOUND = 1;
    public static final int NTF_NAVBAR_SWITCH = 0;
    public static final int NTF_SCREEN_ON_OFF_ANIMATION = 26;
    public static final int NTF_DOUBLE_TAP_POWER = 42;
    public static final int NTF_BATTERY_SAVER_MODE = 47;

    private static final int[] SUPPORTED = {
            NTF_VIBRATOR_THREE_INTENSITY,
            NTF_APP_LOCKER,
            NTF_POP_UP_VIEW,
            NTF_SMOOTH_ANIM_LAUNCHER_FEATURE,
            NTF_SCREENSHOT_SOUND,
            NTF_NAVBAR_SWITCH,
            NTF_SCREEN_ON_OFF_ANIMATION,
            NTF_DOUBLE_TAP_POWER,
            NTF_BATTERY_SAVER_MODE,
    };

    /**
     * Returns {@code true} when every given feature is supported.
     * Signature (varargs {@code int...}) compiles to {@code isSupport([I)Z},
     * exactly what the launcher's reflective call expects.
     */
    public static boolean isSupport(int... features) {
        if (features == null) {
            return false;
        }
        for (int feature : features) {
            boolean found = false;
            for (int supported : SUPPORTED) {
                if (supported == feature) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }
}
