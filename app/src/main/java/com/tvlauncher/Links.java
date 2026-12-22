package com.tvlauncher;

/** Links that arrive from feeds are data from outside: only ordinary web pages may be opened. */
final class Links {
    static boolean isWeb(String url) {
        if (url == null) return false;
        return url.regionMatches(true, 0, "https://", 0, 8) || url.regionMatches(true, 0, "http://", 0, 7);
    }

    private Links() {}
}
