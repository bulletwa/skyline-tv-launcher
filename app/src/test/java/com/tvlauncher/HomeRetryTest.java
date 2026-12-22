package com.tvlauncher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HomeRetryTest {
    @Test
    public void asksAgainALimitedNumberOfTimes() {
        HomeRetry r = new HomeRetry();
        r.begin();
        for (int i = 0; i < HomeRetry.EXTRA_TRIES; i++) assertTrue(r.next());
        assertFalse(r.next());
    }

    @Test
    public void stopsOnceCancelled() {
        HomeRetry r = new HomeRetry();
        r.begin();
        r.cancel();
        assertFalse(r.pending());
        assertFalse(r.next());
    }
}
