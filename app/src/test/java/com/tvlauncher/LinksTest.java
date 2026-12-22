package com.tvlauncher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LinksTest {
    @Test
    public void onlyWebPagesOpen() {
        assertTrue(Links.isWeb("https://example.org/a"));
        assertTrue(Links.isWeb("HTTP://example.org"));
        assertFalse(Links.isWeb("intent://x#Intent;end"));
        assertFalse(Links.isWeb("file:///sdcard/a"));
        assertFalse(Links.isWeb(null));
    }
}
