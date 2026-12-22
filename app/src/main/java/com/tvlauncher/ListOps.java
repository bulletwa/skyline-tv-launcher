package com.tvlauncher;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Small list helpers for the dock customizer. Pure Java. */
final class ListOps {
    private ListOps() {}

    /** Moves the element at {@code from} to {@code to} (clamped). Returns the index it ended up at. */
    static <T> int move(List<T> list, int from, int to) {
        if (from < 0 || from >= list.size()) return from;
        to = Math.max(0, Math.min(list.size() - 1, to));
        if (to == from) return from;
        T item = list.remove(from);
        list.add(to, item);
        return to;
    }

    /**
     * The edited order, plus the saved entries the editor could not show, each put back after the entry that
     * preceded it.
     */
    static <T> List<T> keepUnshown(List<T> saved, List<T> edited, Predicate<T> unshown) {
        List<T> out = new ArrayList<>(edited);
        for (int i = 0; i < saved.size(); i++) {
            T item = saved.get(i);
            if (!unshown.test(item) || out.contains(item)) continue;
            int at = 0;
            for (int j = i - 1; j >= 0; j--) {
                int k = out.indexOf(saved.get(j));
                if (k >= 0) {
                    at = k + 1;
                    break;
                }
            }
            out.add(at, item);
        }
        return out;
    }
}
