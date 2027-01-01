package aether.core;

import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public final class CoreTest {
    private static int passed, failed;

    interface Body { void run() throws Exception; }

    static void test(String name, Body body) {
        try { body.run(); passed++; System.out.println("PASS " + name); }
        catch (Throwable t) { failed++; System.out.println("FAIL " + name + ": " + t); }
    }
    static void check(boolean ok) { if (!ok) throw new AssertionError("check failed"); }
    static void throwsAny(Body b) {
        try { b.run(); } catch (Exception e) { return; }
        throw new AssertionError("expected an exception");
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("aether");

        test("waypoints persist per world", () -> {
            var f = tmp.resolve("points.txt");
            var w = new Waypoints(f);
            var a = w.add("world", "overworld", 1, 2, 3);
            w.add("other", "overworld", 4, 5, 6);
            check(new Waypoints(f).in("world", "overworld").equals(List.of(a)));
            w.remove(a);
            check(new Waypoints(f).in("world", "overworld").isEmpty() && new Waypoints(f).in("other", "overworld").size() == 1);
        });
        test("json round trip", () -> {
            var in = Map.of("a", List.of(1.0, true, "q\"\\\n\u0001"));
            check(Json.parse(Json.write(in)).equals(in));
        });
        test("json rejects junk and deep nesting", () -> {
            for (String bad : new String[] {"", "{", "[1,]", "{\"a\"1}", "1 2", "[".repeat(5000), "\"\\u12"})
                throwsAny(() -> Json.parse(bad));
        });
        test("settings validate and clamp", () -> {
            var m = new Modules().get("zoom");
            check(m.setting("factor").set(99.0) && m.setting("factor").number() == 10);
            check(!m.setting("factor").set("big") && !m.setting("factor").set(Double.NaN));
            var c = new Modules().get("crosshair");
            check(!c.setting("shape").set("star"));
            check(c.setting("color").argb() == 0xFFFFFFFF);
        });
        test("menu search and categories", () -> {
            var m = new Modules();
            check(m.search("CoUnt", null).size() == 6);
            check(m.search("", Module.Category.PVP).size() == 10);
        });
        test("hud stays on screen at many sizes", () -> {
            var box = new HudBox(0, 0);
            box.dragTo(9999, 9999, 854, 480, 60, 12, 4);
            for (int[] s : new int[][] {{320, 240}, {427, 240}, {1200, 540}, {40, 8}}) {
                for (double scale : new double[] {0.5, 1, 3}) {
                    box.resize(scale);
                    int x = box.x(s[0], 60), y = box.y(s[1], 12);
                    check(x >= 0 && y >= 0 && x <= Math.max(0, s[0] - 60 * scale) && y <= Math.max(0, s[1] - 12 * scale));
                }
            }
        });
        test("hud drag snaps, resize clamps, touch slop", () -> {
            var box = new HudBox(0.5, 0.5);
            box.dragTo(3, 100, 400, 200, 50, 10, 4);
            check(box.x(400, 50) == 0);
            box.resize(100); check(box.scale == 3);
            box.resize(Double.NaN); check(box.scale == 3);
            box.reset();
            check(box.contains(box.x(400, 50) - 5, box.y(200, 10), 400, 200, 50, 10, 6));
        });
        test("cps window", () -> {
            var c = new ClickCounter();
            for (int t = 0; t < 2000; t += 100) c.click(t);
            check(c.cps(1900) == 10 && c.cps(2899) == 1 && c.cps(2900) == 0);
        });
        test("profiles save, load, list, delete", () -> {
            var store = new ProfileStore(tmp.resolve("p"));
            var a = new Modules();
            a.get("ping").enabled = true;
            a.get("fps").hud.fx = 0.75;
            a.get("crosshair").setting("shape").set("dot");
            store.save("PvP", a);
            var b = new Modules();
            check(store.load("PvP", b) && Json.write(a.save()).equals(Json.write(b.save())));
            check(store.list().equals(List.of("PvP")));
            store.delete("PvP");
            check(store.list().isEmpty() && !store.load("PvP", b));
        });
        test("damaged profile falls back to backup, even after another save", () -> {
            var store = new ProfileStore(tmp.resolve("q"));
            var a = new Modules();
            a.get("ping").enabled = true;
            store.save("main", a);
            store.save("main", a);
            Files.writeString(tmp.resolve("q/main.json"), "{broken");
            var b = new Modules();
            check(store.load("main", b) && b.get("ping").enabled);
            store.save("main", b);
            Files.writeString(tmp.resolve("q/main.json"), "");
            check(store.load("main", new Modules()));
        });
        test("profile names cannot escape the folder", () -> {
            var store = new ProfileStore(tmp.resolve("r"));
            for (String bad : new String[] {"../x", "a/b", "", "   ", "x".repeat(25)})
                throwsAny(() -> store.save(bad, new Modules()));
        });
        test("share codes", () -> {
            var a = new Modules();
            a.get("keystrokes").enabled = true;
            a.get("zoom").setting("factor").set(6.0);
            var b = new Modules();
            ProfileStore.importCode(ProfileStore.export(a), b);
            check(Json.write(a.save()).equals(Json.write(b.save())));
            for (String bad : new String[] {"hello", "AETHER1:!!!", "AETHER1:abcd"})
                throwsAny(() -> ProfileStore.importCode(bad, b));
            check(b.get("keystrokes").enabled);
        });
        test("mod folder toggles jars and protects required ones", () -> {
            Path mods = Files.createDirectories(tmp.resolve("mods"));
            for (String id : new String[] {"sodium", "fabric-api"}) {
                try (var z = new ZipOutputStream(Files.newOutputStream(mods.resolve(id + ".jar")))) {
                    z.putNextEntry(new ZipEntry("fabric.mod.json"));
                    z.write(("{\"id\":\"" + id + "\",\"name\":\"" + id + "\",\"version\":\"1\"}").getBytes());
                }
            }
            Files.writeString(mods.resolve("broken.jar"), "not a zip");
            var folder = new ModFolder(mods);
            var list = folder.list();
            check(list.size() == 3);
            var sodium = list.stream().filter(e -> e.id().equals("sodium")).findFirst().orElseThrow();
            var off = folder.setEnabled(sodium, false);
            check(!off.enabled() && Files.exists(mods.resolve("sodium.jar.disabled")));
            check(folder.setEnabled(off, true).enabled());
            var api = list.stream().filter(e -> e.id().equals("fabric-api")).findFirst().orElseThrow();
            throwsAny(() -> folder.setEnabled(api, false));
        });

        System.out.println(passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }
}
