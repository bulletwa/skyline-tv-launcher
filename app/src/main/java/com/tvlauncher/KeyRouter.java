package com.tvlauncher;

import android.view.KeyEvent;
import android.view.View;

import java.util.List;

/** What the remote's keys do on the home screen. */
final class KeyRouter {
    private final MainActivity a;

    KeyRouter(MainActivity a) {
        this.a = a;
    }

    private void focusDock() {
        if (a.lastDockFocus != null) a.lastDockFocus.requestFocus();
        else if (!a.dockTiles.isEmpty()) a.dockTiles.get(0).requestFocus();
    }

    /**
     * Pressing Left/Right at the end of a row must stay in that row. Without this the focus search finds the
     * nearest focusable thing in that direction and jumps into the dock from the cards or header.
     */
    private boolean atSideEdge(View f, int key) {
        boolean left = key == KeyEvent.KEYCODE_DPAD_LEFT;
        List<? extends View> row = null;
        if (a.headerButtons.contains(f)) row = a.headerButtons;
        else if (a.homeCards.visibleViews().contains(f)) row = a.homeCards.visibleViews();
        if (row != null) {
            int i = row.indexOf(f);
            return KeyRules.atRowEdge(i, row.size(), left);
        }
        int g = a.gridTiles.indexOf(f);
        return g >= 0 && KeyRules.atGridEdge(g, a.gridTiles.size(), MainActivity.GRID_COLS, left);
    }

    /** True or false when the key is dealt with here; null to let the system handle it as usual. */
    Boolean handle(KeyEvent ev) {
        if (ev.getAction() != KeyEvent.ACTION_DOWN) {
            int uk = ev.getKeyCode();
            if (a.edit.swallowCenterUp && (uk == KeyEvent.KEYCODE_DPAD_CENTER || uk == KeyEvent.KEYCODE_ENTER)) {
                a.edit.swallowCenterUp = false; // the OK that dropped an app must not also open it
                return true;
            }
            if (uk == KeyEvent.KEYCODE_DPAD_CENTER || uk == KeyEvent.KEYCODE_ENTER) a.ui.removeCallbacks(a.edit.holdOpen);
            if (a.edit.moving) return true;
            // In clean mode nothing is highlighted: swallow the key-up so it cannot click something unseen.
            return a.clean && a.getCurrentFocus() == a.cleanAnchor ? Boolean.TRUE : null;
        }
        View f = a.getCurrentFocus();
        int k = ev.getKeyCode();
        List<CardView> cards = a.homeCards.visibleViews();

        // A fresh OK press forgets any release that was meant to be swallowed but went to a dialog instead.
        if ((k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER) && ev.getRepeatCount() == 0 && !a.edit.moving) a.edit.swallowCenterUp = false;
        if (a.edit.moving) { // carrying a dock app: only these keys do anything
            if (k == KeyEvent.KEYCODE_DPAD_LEFT) a.edit.moveStep(-1);
            else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) a.edit.moveStep(1);
            else if (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER) { a.edit.endMove(true); a.edit.swallowCenterUp = true; }
            else if (k == KeyEvent.KEYCODE_BACK) a.edit.endMove(false);
            return true;
        }

        if ((k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER) && ev.getRepeatCount() == 0
                && f instanceof TileView && a.dockTiles.contains(f) && !a.edit.moving) {
            a.ui.removeCallbacks(a.edit.holdOpen);
            a.ui.postDelayed(a.edit.holdOpen, a.edit.HOLD_MS); // the system waits ~500 ms for a long press; a held OK feels quicker at 300
        }
        // Holding OK on a dock app: the first repeat opens its menu; the release afterwards must not open the app.
        if ((k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER) && ev.getRepeatCount() > 0
                && f instanceof TileView && a.dockTiles.contains(f)) {
            if (!a.edit.swallowCenterUp) {
                a.edit.swallowCenterUp = true;
                f.setPressed(false);
                a.edit.showDockMenu((AppEntry) f.getTag());
            }
            return true;
        }
        if (k == KeyEvent.KEYCODE_MENU && f instanceof TileView) {
            a.showAppOptions((AppEntry) f.getTag());
            return true;
        }
        if (k == KeyEvent.KEYCODE_BACK) {
            if (a.clean) a.cm.exitClean();
            else if (!a.dockTiles.isEmpty()) a.focusRecentDock();
            return true;
        }
        if (f == null) return null;

        // ---- clean mode: apps hidden, header only
        if (a.clean) {
            if (f == a.cleanAnchor) {
                if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) a.turnCleanDock(k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1);
                else if ((k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER) && ev.getRepeatCount() == 0) a.launchCleanDock();
                else if (k == KeyEvent.KEYCODE_DPAD_DOWN) a.cm.exitClean();
                else if (k == KeyEvent.KEYCODE_DPAD_UP) a.headerButtons.get(a.headerButtons.size() - 1).requestFocus();
                return true; // nothing else does anything while the screen is clean
            }
            if (a.headerButtons.contains(f) && k == KeyEvent.KEYCODE_DPAD_DOWN) {
                a.cm.exitClean();
                return true;
            }
        }

        // ---- the dock is a ring: Left/Right turn it and never reach an end
        if ((k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) && a.dockTiles.contains(f)) {
            int next = DockFocus.step(a.dockTiles.indexOf(f), k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1, a.dockTiles.size());
            a.dockTiles.get(next).requestFocus();
            return true; // the stock focus search cannot see the carousel's moving apps, so we do the moving
        }

        // ---- left/right in the other rows never leave the row they are in
        if ((k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) && atSideEdge(f, k)) return true;

        if (k == KeyEvent.KEYCODE_DPAD_UP) {
            if (a.headerButtons.contains(f)) { // the top of the screen: one more Up hides everything but the clock
                if (a.prefs.cleanOnUp()) a.cm.enterClean();
                return true;
            }
            if (cards.contains(f)) {
                a.headerButtons.get(Math.min(cards.indexOf(f), a.headerButtons.size() - 1)).requestFocus();
                return true;
            }
            if (a.dockTiles.contains(f)) {
                if (!cards.isEmpty()) cards.get(0).requestFocus();
                else if (a.prefs.cleanOnUp()) a.cm.enterClean();
                else a.headerButtons.get(a.headerButtons.size() - 1).requestFocus();
                return true;
            }
            if (a.gridTiles.contains(f) && a.gridTiles.indexOf(f) < MainActivity.GRID_COLS && a.lastDockFocus != null) {
                a.lastDockFocus.requestFocus();
                return true;
            }
        }
        if (k == KeyEvent.KEYCODE_DPAD_DOWN) {
            if (a.headerButtons.contains(f)) {
                if (!cards.isEmpty()) cards.get(Math.min(a.headerButtons.indexOf(f), cards.size() - 1)).requestFocus();
                else focusDock();
                return true;
            }
            if (cards.contains(f)) {
                focusDock();
                return true;
            }
            if (a.dockTiles.contains(f)) {
                if (!a.gridTiles.isEmpty()) a.gridTiles.get(0).requestFocus();
                return true;
            }
        }
        return null;
    }
}
