package com.tvlauncher;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import org.junit.Test;

public class KeepUnshownTest {
    @Test
    public void hiddenEntriesKeepTheirPlaceThroughAReorder() {
        assertEquals(Arrays.asList("c", "a", "x", "b"), ListOps.keepUnshown(
                Arrays.asList("a", "x", "b", "c"), Arrays.asList("c", "a", "b"), "x"::equals));
    }

    @Test
    public void removedEntriesStayRemoved() {
        assertEquals(Arrays.asList("x", "b"), ListOps.keepUnshown(
                Arrays.asList("x", "a", "b"), Arrays.asList("b"), "x"::equals));
    }
}
