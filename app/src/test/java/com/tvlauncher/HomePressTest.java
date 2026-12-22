package com.tvlauncher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HomePressTest {
    @Test
    public void aTapGoesHomeAndAHoldDoesNot() {
        HomePress p = new HomePress();
        p.down(true, false, true);
        assertTrue(p.ours());
        assertTrue(p.tap());
        p.hold();
        assertFalse(p.tap());
        p.down(true, false, true); // the next press starts fresh
        assertTrue(p.tap());
    }

    @Test
    public void leftToTheSystemWhenItMustHandleIt() {
        HomePress p = new HomePress();
        p.down(false, false, true);
        assertFalse(p.ours());
        p.down(true, true, true);
        assertFalse(p.ours());
        p.down(true, false, false);
        assertFalse(p.ours());
        assertFalse(p.tap());
    }
}
