package aether.core;

import java.util.*;
import static aether.core.Module.Category.*;
import static aether.core.Setting.*;

/** The catalogue of mods and their settings. Game code reads these; it never redefines them. */
public final class Modules {
    private final Map<String, Module> byId = new LinkedHashMap<>();

    public Modules() {
        add(new Module("fps", "FPS Counter", HUD, true, new HudBox(0, 0), color("color", "Text colour", 0xFFFFFFFF), toggle("bg", "Background", true)));
        add(new Module("cps", "CPS Counter", HUD, true, new HudBox(0, 0.08), color("color", "Text colour", 0xFFFFFFFF), toggle("right", "Show right clicks", true)));
        add(new Module("ping", "Ping Display", HUD, false, new HudBox(0, 0.16), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("coords", "Coordinates", HUD, true, new HudBox(1, 0), toggle("facing", "Show facing", true), slider("decimals", "Decimals", 0, 0, 2)));
        add(new Module("keystrokes", "Keystrokes", HUD, false, new HudBox(1, 0.35), color("pressed", "Pressed colour", 0xFFFFFFFF), toggle("mouse", "Mouse buttons", true), toggle("space", "Space bar", true)));
        add(new Module("compass", "Compass", HUD, true, new HudBox(0.5, 0), color("color", "Marker colour", 0xFFFFFFFF)));
        add(new Module("armor", "Armor Status", HUD, false, new HudBox(0, 0.6), choice("style", "Durability", "number", "percent", "bar")));
        add(new Module("potions", "Potion Effects", HUD, false, new HudBox(1, 0.7), toggle("time", "Show time left", true)));
        add(new Module("crosshair", "Crosshair", PVP, false, null, choice("shape", "Shape", "cross", "dot", "circle", "square"),
                slider("size", "Size", 5, 1, 20), slider("gap", "Gap", 2, 0, 10), color("color", "Colour", 0xFFFFFFFF), toggle("outline", "Outline", true)));
        add(new Module("sprint", "Toggle Sprint", PVP, false, new HudBox(0, 0.92), toggle("label", "Show status", true)));
        add(new Module("zoom", "Zoom", VISUAL, true, null, choice("mode", "Button", "hold", "toggle"), slider("factor", "Magnification", 4, 1.5, 10), toggle("smooth", "Smooth", true)));
        add(new Module("clock", "Clock", HUD, false, new HudBox(0.22, 0.12), color("color", "Text colour", 0xFFFFFFFF), choice("source", "Time", "real", "game")));
        add(new Module("days", "Day Counter", HUD, false, new HudBox(0.22, 0.21), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("speed", "Speed", HUD, false, new HudBox(0.22, 0.3), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("memory", "Memory Usage", HUD, false, new HudBox(0.22, 0.39), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("server", "Server Address", HUD, false, new HudBox(0.22, 0.48), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("biome", "Biome", HUD, false, new HudBox(0.22, 0.57), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("light", "Light Level", HUD, false, new HudBox(0.22, 0.66), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("saturation", "Saturation", HUD, false, new HudBox(0.22, 0.75), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("itemcount", "Item Counter", HUD, false, new HudBox(0.72, 0.12), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("combo", "Combo Counter", HUD, false, new HudBox(0.72, 0.21), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("reach", "Reach Display", HUD, false, new HudBox(0.72, 0.3), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("stopwatch", "Stopwatch", HUD, false, new HudBox(0.72, 0.39), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("playtime", "Playtime", HUD, false, new HudBox(0.72, 0.48), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("pack", "Pack Display", HUD, false, new HudBox(0.72, 0.57), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("waypoints", "Waypoints", HUD, false, new HudBox(0.72, 0.66), color("color", "Text colour", 0xFFFFFFFF), toggle("distance", "Show distance", true)));
        add(new Module("sneak", "Toggle Sneak", PVP, false, null));
        add(new Module("hitbox", "Hitboxes", PVP, false, null));
        add(new Module("hurtcam", "No Hurt Cam", PVP, false, null));
        add(new Module("freelook", "Freelook", PVP, false, null));
        add(new Module("snaplook", "Snaplook", PVP, false, null, choice("view", "View", "back", "front")));
        add(new Module("fullbright", "Fullbright", VISUAL, false, null));
        add(new Module("time", "Time Changer", VISUAL, false, null, choice("time", "Time of day", "noon", "sunrise", "sunset", "midnight")));
        add(new Module("weather", "Weather Changer", VISUAL, false, null, choice("weather", "Weather", "clear", "rain", "thunder")));
        add(new Module("fov", "Steady FOV", VISUAL, false, null));
        add(new Module("bobbing", "No View Bobbing", VISUAL, false, null));
        add(new Module("chunks", "Chunk Borders", VISUAL, false, null));
        add(new Module("scoreboard", "Hide Scoreboard", VISUAL, false, null));
        add(new Module("bossbar", "Hide Boss Bar", VISUAL, false, null));
        add(new Module("titles", "Hide Titles", VISUAL, false, null));
        add(new Module("chattime", "Chat Timestamps", UTILITY, false, null));
        add(new Module("outline", "Block Outline", VISUAL, false, null, color("color", "Colour", 0xFFFFFFFF), slider("width", "Thickness", 2, 1, 6)));
        add(new Module("hitcolor", "Hit Color", PVP, false, null, color("color", "Colour", 0xFF40C8FF)));
        add(new Module("tnt", "TNT Countdown", VISUAL, false, null));
        add(new Module("itemphysics", "Item Physics", VISUAL, false, null));
        add(new Module("crits", "More Crits", PVP, false, null, slider("amount", "Amount", 2, 1, 5), toggle("sharp", "Sharpness sparks", true)));
        add(new Module("noparticles", "Hide Particles", VISUAL, false, null));
        add(new Module("nofire", "Hide Fire Overlay", VISUAL, false, null));
        add(new Module("motionblur", "Motion Blur", VISUAL, false, null, choice("strength", "Strength", "low", "medium", "high")));
        add(new Module("screenshots", "Screenshots", UTILITY, false, null));
        add(new Module("autotext", "Auto Text", UTILITY, false, null, choice("message", "Message", "gg", "gl hf", "wp", "hello")));
        add(new Module("cooldowns", "Cooldowns", HUD, false, new HudBox(0.28, 0.22), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("tracker", "Item Tracker", HUD, false, new HudBox(0.72, 0.22), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("pvpinfo", "PvP Info", HUD, false, new HudBox(0.28, 0.5), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("waila", "WAILA", HUD, false, new HudBox(0.5, 0.08), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("teamview", "Team View", HUD, false, new HudBox(0.72, 0.5), color("color", "Text colour", 0xFFFFFFFF)));
        add(new Module("shinypots", "Shiny Pots", PVP, false, null));
        add(new Module("menublur", "Menu Blur", VISUAL, false, null, slider("amount", "Amount", 8, 0, 10)));
        add(new Module("saturation2", "Color Saturation", VISUAL, false, null, choice("level", "Level", "vivid", "max", "grey")));
        add(new Module("fog", "Fog Customizer", VISUAL, false, null));
        add(new Module("items2d", "2D Items", VISUAL, false, null));
        add(new Module("nametags", "NameTags", VISUAL, false, null));
        add(new Module("nickhider", "Nick Hider", UTILITY, false, null, choice("name", "Shown as", "You", "Player", "Hidden")));
        add(new Module("tooltips", "Scrollable Tooltips", UTILITY, false, null));
        add(new Module("tabping", "Tab Editor", UTILITY, false, null));
        add(new Module("badge", "Aether Logo", UTILITY, true, null));
        add(new Module("theme", "Theme", VISUAL, true, null, choice("accent", "Colour", "graphite", "gold", "purple", "teal", "rose", "blue"),
                slider("opacity", "Panel opacity", 110, 0, 255), slider("radius", "Corner radius", 0, 0, 7), toggle("border", "Panel border", false), toggle("mainmenu", "Aether main menu", true)));
        add(new Module("menusky", "Aether Sky", VISUAL, true, null));
        add(new Module("deathanim", "Death Animations", VISUAL, false, null, choice("style", "Style", "rise", "spin", "sink", "flip"),
                toggle("particles", "Soul particles", true), toggle("own", "Watch your own death", true)));
        add(new Module("fpsboost", "FPS Boost", UTILITY, false, null));
    }

    private void add(Module m) {
        if (byId.put(m.id, m) != null) throw new IllegalStateException("duplicate module " + m.id);
    }

    public Module get(String id) {
        Module m = byId.get(id);
        if (m == null) throw new NoSuchElementException("no module " + id);
        return m;
    }

    public Collection<Module> all() { return Collections.unmodifiableCollection(byId.values()); }

    public List<Module> search(String query, Module.Category category) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        return byId.values().stream()
                .filter(m -> category == null || m.category == category)
                .filter(m -> m.name.toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    public Map<String, Object> save() {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Module m : byId.values()) {
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("enabled", m.enabled);
            Map<String, Object> s = new LinkedHashMap<>();
            m.settings.values().forEach(x -> s.put(x.id, x.raw()));
            o.put("settings", s);
            if (m.hud != null) o.put("hud", List.of(m.hud.fx, m.hud.fy, m.hud.scale));
            out.put(m.id, o);
        }
        return out;
    }

    /** Resets everything, then applies what is valid. Unknown or malformed entries are skipped. */
    public void load(Map<String, Object> data) {
        byId.values().forEach(Module::reset);
        for (var e : data.entrySet()) {
            Module m = byId.get(e.getKey());
            if (m == null || !(e.getValue() instanceof Map<?, ?> o)) continue;
            if (o.get("enabled") instanceof Boolean b) m.enabled = b;
            if (o.get("settings") instanceof Map<?, ?> s) {
                for (Setting x : m.settings.values()) x.set(s.get(x.id));
            }
            if (m.hud != null && o.get("hud") instanceof List<?> h && h.size() == 3
                    && h.get(0) instanceof Number a && h.get(1) instanceof Number b && h.get(2) instanceof Number c
                    && Double.isFinite(a.doubleValue()) && Double.isFinite(b.doubleValue())) {
                m.hud.fx = Math.clamp(a.doubleValue(), 0.0, 1.0);
                m.hud.fy = Math.clamp(b.doubleValue(), 0.0, 1.0);
                m.hud.resize(c.doubleValue());
            }
        }
    }
}
