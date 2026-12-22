package com.tvlauncher;

/**
 * One press of the Home key: whether we take it from the system, and whether it was a tap or a hold. Pure Java; the
 * caller runs the hold timer.
 */
final class HomePress {
    static final long HOLD_MS = 450;
    private boolean ours, held;

    /** A new press. It is left to the system when Home is not ours, or it is needed to wake the TV. */
    void down(boolean skylineHome, boolean dreaming, boolean screenOn) {
        ours = skylineHome && !dreaming && screenOn;
        held = false;
    }

    /** True while this press is ours: both its events are consumed and the hold timer runs. */
    boolean ours() { return ours; }

    /** The hold timer fired. */
    void hold() { held = true; }

    /** The key came up: true if it was a tap of ours, so the home screen should be shown. */
    boolean tap() { return ours && !held; }
}
