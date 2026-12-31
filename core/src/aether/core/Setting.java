package aether.core;

import java.util.List;

/** A typed, validated option. Bad values from disk or a shared code are ignored. */
public final class Setting {
    public enum Type { TOGGLE, SLIDER, CHOICE, COLOR }

    public final String id, name;
    public final Type type;
    public final double min, max;
    public final List<String> choices;
    private final Object fallback;
    private Object value;

    private Setting(String id, String name, Type type, Object fallback, double min, double max, List<String> choices) {
        this.id = id; this.name = name; this.type = type; this.fallback = fallback;
        this.min = min; this.max = max; this.choices = choices; this.value = fallback;
    }

    public static Setting toggle(String id, String name, boolean def) {
        return new Setting(id, name, Type.TOGGLE, def, 0, 1, List.of());
    }
    public static Setting slider(String id, String name, double def, double min, double max) {
        return new Setting(id, name, Type.SLIDER, def, min, max, List.of());
    }
    public static Setting choice(String id, String name, String... options) {
        return new Setting(id, name, Type.CHOICE, options[0], 0, 0, List.of(options));
    }
    public static Setting color(String id, String name, int argb) {
        return new Setting(id, name, Type.COLOR, (double) (argb & 0xFFFFFFFFL), 0, 0xFFFFFFFFL, List.of());
    }

    public boolean on() { return (Boolean) value; }
    public double number() { return ((Number) value).doubleValue(); }
    public int argb() { return (int) (long) number(); }
    public String choice() { return (String) value; }
    public Object raw() { return value; }
    public void reset() { value = fallback; }

    /** @return true if the value was accepted (sliders are clamped to their range) */
    public boolean set(Object v) {
        switch (type) {
            case TOGGLE -> { if (v instanceof Boolean) { value = v; return true; } }
            case SLIDER, COLOR -> {
                if (v instanceof Number n && Double.isFinite(n.doubleValue())) {
                    value = Math.clamp(n.doubleValue(), min, max);
                    return true;
                }
            }
            case CHOICE -> { if (v instanceof String s && choices.contains(s)) { value = s; return true; } }
        }
        return false;
    }
}
