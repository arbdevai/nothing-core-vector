package android.view;

/**
 * Stand-in for the Nothing OS framework class
 * {@code android.view.NtWindowManager}.
 *
 * On Nothing OS this is a framework class (in the system framework, not in
 * any app) that exposes Nothing's window-manager extensions, including the
 * app-locker state. It does not exist in this ROM's framework — the
 * on-device dex check (2026-12-03, {@code /system/framework/framework.jar},
 * 32,956 types) confirms it is MISSING — so any direct call to it dies
 * with {@code NoClassDefFoundError}.
 *
 * Signatures verified against the launcher's own dex — the only direct
 * call site:
 * <ul>
 *   <li>{@code NotificationContainer.isAppLocked(NotificationInfo)} calls
 *       static {@code getInstance()} and then instance
 *       {@code isAppLocked(String packageName, int uid)} returning
 *       {@code boolean}. It is called directly from
 *       {@code applyNotificationInfos} (line 341) with NO feature-flag
 *       gate, so it is hit whenever the long-press / notification popup
 *       shows notifications — 6 launcher crashes in 2 minutes
 *       (2026-12-03 17:16:09–17:17:53) before this stub existed.</li>
 * </ul>
 *
 * This ROM has no app locker, so {@code isAppLocked} always returns
 * {@code false} (no app is locked). Nothing in the stub throws or calls
 * into the system.
 *
 * Note: this is a framework class in the {@code android.view} package,
 * not a {@code com.nothing.*} class. It is injected the same way as the
 * other stubs — the core's framework jar is added to each Nothing app's
 * classloader via {@code BaseDexClassLoader.addDexPath} — because the
 * class is absent from the ROM's boot classpath, the injected dex is the
 * only place it can resolve from. (The launcher's other
 * {@code NtWindowManager} references — in {@code AbsSwipeUpHandler} and
 * {@code WindowModeHelper} — are safe already: they go through the
 * {@code z2/g} reflection helper, which catches
 * {@code ClassNotFoundException} and returns a failure Result instead of
 * crashing.)
 */
public class NtWindowManager {

    private static final NtWindowManager sInstance = new NtWindowManager();

    private NtWindowManager() {
    }

    /** Returns the singleton instance. */
    public static NtWindowManager getInstance() {
        return sInstance;
    }

    /**
     * Returns whether the given app (package + uid) is locked by Nothing's
     * app locker. Always {@code false} on this ROM — there is no app
     * locker here.
     */
    public boolean isAppLocked(String packageName, int uid) {
        return false;
    }
}
