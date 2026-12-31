package aether.core;

import java.util.*;

/** Small strict JSON reader/writer, so the core has no dependencies. */
public final class Json {
    private static final int MAX_DEPTH = 32;
    private final String s;
    private int i, depth;

    private Json(String s) { this.s = s; }

    public static Object parse(String text) {
        Json j = new Json(text);
        Object v = j.value();
        j.skip();
        if (j.i != text.length()) throw j.fail("trailing data");
        return v;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> object(Object o) {
        if (o instanceof Map<?, ?> m) return (Map<String, Object>) m;
        throw new IllegalArgumentException("expected a JSON object");
    }

    public static String write(Object v) {
        StringBuilder b = new StringBuilder();
        write(v, b);
        return b.toString();
    }

    private static void write(Object v, StringBuilder b) {
        if (v == null || v instanceof Boolean) b.append(v);
        else if (v instanceof Number n) {
            double d = n.doubleValue();
            if (!Double.isFinite(d)) throw new IllegalArgumentException("non-finite number");
            if (d == Math.rint(d) && Math.abs(d) < 1e15) b.append((long) d); else b.append(d);
        } else if (v instanceof String str) quote(str, b);
        else if (v instanceof Map<?, ?> m) {
            b.append('{');
            boolean first = true;
            for (var e : m.entrySet()) {
                if (!first) b.append(',');
                first = false;
                quote(String.valueOf(e.getKey()), b);
                b.append(':');
                write(e.getValue(), b);
            }
            b.append('}');
        } else if (v instanceof Iterable<?> it) {
            b.append('[');
            boolean first = true;
            for (Object o : it) {
                if (!first) b.append(',');
                first = false;
                write(o, b);
            }
            b.append(']');
        } else throw new IllegalArgumentException("cannot write " + v.getClass());
    }

    private static void quote(String str, StringBuilder b) {
        b.append('"');
        for (char c : str.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        b.append('"');
    }

    private IllegalArgumentException fail(String why) { return new IllegalArgumentException("bad JSON at " + i + ": " + why); }

    private void skip() { while (i < s.length() && " \t\r\n".indexOf(s.charAt(i)) >= 0) i++; }

    private char next() {
        if (i >= s.length()) throw fail("unexpected end");
        return s.charAt(i++);
    }

    private boolean take(char c) {
        skip();
        if (i < s.length() && s.charAt(i) == c) { i++; return true; }
        return false;
    }

    private Object value() {
        skip();
        if (i >= s.length()) throw fail("unexpected end");
        char c = s.charAt(i);
        if (c == '{') {
            if (++depth > MAX_DEPTH) throw fail("too deep");
            i++;
            Map<String, Object> m = new LinkedHashMap<>();
            if (!take('}')) {
                do {
                    skip();
                    String k = string();
                    if (!take(':')) throw fail("expected ':'");
                    m.put(k, value());
                } while (take(','));
                if (!take('}')) throw fail("expected '}'");
            }
            depth--;
            return m;
        }
        if (c == '[') {
            if (++depth > MAX_DEPTH) throw fail("too deep");
            i++;
            List<Object> l = new ArrayList<>();
            if (!take(']')) {
                do l.add(value()); while (take(','));
                if (!take(']')) throw fail("expected ']'");
            }
            depth--;
            return l;
        }
        if (c == '"') return string();
        for (var word : new String[] {"true", "false", "null"}) {
            if (s.startsWith(word, i)) {
                i += word.length();
                return word.equals("null") ? null : Boolean.valueOf(word);
            }
        }
        int start = i;
        while (i < s.length() && "+-.eE0123456789".indexOf(s.charAt(i)) >= 0) i++;
        try {
            return Double.parseDouble(s.substring(start, i));
        } catch (NumberFormatException e) {
            throw fail("expected a value");
        }
    }

    private String string() {
        if (next() != '"') throw fail("expected string");
        StringBuilder b = new StringBuilder();
        while (true) {
            char c = next();
            if (c == '"') return b.toString();
            if (c != '\\') { b.append(c); continue; }
            char e = next();
            switch (e) {
                case 'n' -> b.append('\n');
                case 't' -> b.append('\t');
                case 'r' -> b.append('\r');
                case 'b' -> b.append('\b');
                case 'f' -> b.append('\f');
                case 'u' -> {
                    if (i + 4 > s.length()) throw fail("short escape");
                    b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                    i += 4;
                }
                case '"', '\\', '/' -> b.append(e);
                default -> throw fail("unknown escape");
            }
        }
    }
}
