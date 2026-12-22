package com.tvlauncher;

/** Where Left and Right must stop instead of jumping into another row. Pure Java. */
final class KeyRules {
    static boolean atRowEdge(int index, int size, boolean left) {
        return left ? index == 0 : index == size - 1;
    }

    static boolean atGridEdge(int index, int size, int cols, boolean left) {
        return left ? index % cols == 0 : index % cols == cols - 1 || index == size - 1;
    }

    private KeyRules() {}
}
