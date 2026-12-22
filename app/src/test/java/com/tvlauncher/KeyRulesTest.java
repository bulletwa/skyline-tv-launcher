package com.tvlauncher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class KeyRulesTest {
    @Test
    public void rowsStopAtBothEnds() {
        assertTrue(KeyRules.atRowEdge(0, 3, true));
        assertTrue(KeyRules.atRowEdge(2, 3, false));
        assertFalse(KeyRules.atRowEdge(1, 3, false));
    }

    @Test
    public void gridStopsAtColumnEdgesAndTheLastApp() {
        assertTrue(KeyRules.atGridEdge(4, 10, 4, true));
        assertTrue(KeyRules.atGridEdge(3, 10, 4, false));
        assertTrue(KeyRules.atGridEdge(9, 10, 4, false));
        assertFalse(KeyRules.atGridEdge(5, 10, 4, false));
    }
}
