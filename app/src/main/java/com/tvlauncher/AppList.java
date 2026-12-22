package com.tvlauncher;

import java.util.ArrayList;
import java.util.List;

/** The apps the launcher knows about (with the PlayStation entry) and the saved dock order over them. */
final class AppList {
    private static final String[] PREFERRED = {
            "com.google.android.youtube.tv", "com.netflix.ninja", "com.amazon.amazonvideo.livingroom",
            "com.disney.disneyplus", "in.startv.hotstar", "com.google.android.youtube.tvmusic",
            "com.spotify.tv.android", "com.plexapp.android", "com.android.vending",
            "com.google.android.apps.youtube.music", "org.xbmc.kodi"
    };

    private final Prefs prefs;
    private final Ps5 ps5;
    List<AppEntry> all = new ArrayList<>();

    AppList(Prefs prefs, Ps5 ps5) {
        this.prefs = prefs;
        this.ps5 = ps5;
    }

    AppEntry find(String pkg) {
        for (AppEntry e : all) if (e.pkg.equals(pkg)) return e;
        return null;
    }

    /**
     * Sets {@code all} to the installed apps plus, when the TV has a PlayStation on an HDMI input, a
     * "PlayStation 5" entry. The first time it is found it is also added to the end of the dock (once; if you
     * later remove it, it stays removed).
     */
    void set(List<AppEntry> apps) {
        List<AppEntry> out = new ArrayList<>(apps);
        Ps5.Info p = ps5.find();
        if (p != null) {
            out.add(AppEntry.playStation(p.name, p.port()));
            java.util.Collections.sort(out, (a, b) -> a.label.compareToIgnoreCase(b.label));
        }
        all = out;
        if (p != null && !prefs.str("ps5_dock_added", "").equals("1")) {
            List<String> dock = new ArrayList<>(dockPkgs());
            if (!dock.contains(Ps5.DOCK_ID)) dock.add(Ps5.DOCK_ID);
            prefs.setDock(dock);
            prefs.putStr("ps5_dock_added", "1");
        }
    }

    List<String> dockPkgs() {
        List<String> saved = prefs.dock();
        if (saved != null) return saved;
        List<String> out = new ArrayList<>();
        for (String p : PREFERRED) if (find(p) != null) out.add(p);
        for (AppEntry e : all) {
            if (out.size() >= 8) break;
            if (!out.contains(e.pkg)) out.add(e.pkg);
        }
        return out;
    }

    /** A dock entry that cannot be shown right now (hidden, uninstalled, console unplugged): its place is kept. */
    boolean notShown(String pkg) {
        return find(pkg) == null || prefs.hidden().contains(pkg);
    }
}
