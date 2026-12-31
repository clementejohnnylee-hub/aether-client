package aether.core;

import java.util.*;

/** One mod in the Mods Menu: on/off, its settings, and a HUD box if it draws on screen. */
public final class Module {
    public enum Category { HUD, PVP, VISUAL, UTILITY }

    public final String id, name;
    public final Category category;
    public final HudBox hud;
    public final Map<String, Setting> settings = new LinkedHashMap<>();
    private final boolean defaultEnabled;
    public boolean enabled;

    public Module(String id, String name, Category category, boolean enabled, HudBox hud, Setting... list) {
        this.id = id; this.name = name; this.category = category;
        this.enabled = this.defaultEnabled = enabled; this.hud = hud;
        for (Setting s : list) settings.put(s.id, s);
    }

    public Setting setting(String key) {
        Setting s = settings.get(key);
        if (s == null) throw new NoSuchElementException(id + " has no setting " + key);
        return s;
    }

    public void reset() {
        enabled = defaultEnabled;
        settings.values().forEach(Setting::reset);
        if (hud != null) hud.reset();
    }
}
