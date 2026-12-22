package com.tvlauncher;

/**
 * How often to ask again for our launcher after a Home press. Android holds other apps' starts for about 5 s after
 * Home, and a second press restarts that hold, so one request is not always enough.
 */
final class HomeRetry {
    /** Just past the system's hold. */
    static final long WAIT_MS = 5500;
    static final int EXTRA_TRIES = 2;
    private int left;

    /** The stock home appeared: a new takeover starts. */
    void begin() { left = EXTRA_TRIES; }

    /** Our launcher is up, or the user pressed something else and is doing other things. */
    void cancel() { left = 0; }

    boolean pending() { return left > 0; }

    /** True if another start should be asked for. */
    boolean next() {
        if (left <= 0) return false;
        left--;
        return true;
    }
}
