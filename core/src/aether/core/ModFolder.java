package aether.core;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

/** Lists the instance's mods and turns them on or off by renaming (applies on next launch). */
public final class ModFolder {
    private static final String OFF = ".disabled";
    private static final Set<String> PROTECTED = Set.of("aether", "fabric-api", "fabricloader");

    public record Entry(String file, String id, String name, String version, boolean enabled) {
        public boolean locked() { return PROTECTED.contains(id); }
    }

    private final Path dir;

    public ModFolder(Path dir) { this.dir = dir; }

    public List<Entry> list() throws IOException {
        if (!Files.isDirectory(dir)) return List.of();
        try (var files = Files.list(dir)) {
            return files.filter(Files::isRegularFile)
                    .filter(p -> { String n = p.getFileName().toString(); return n.endsWith(".jar") || n.endsWith(".jar" + OFF); })
                    .map(ModFolder::read)
                    .sorted(Comparator.comparing((Entry e) -> e.name().toLowerCase(Locale.ROOT))).toList();
        }
    }

    private static Entry read(Path p) {
        String file = p.getFileName().toString();
        boolean enabled = !file.endsWith(OFF);
        try (ZipFile zip = new ZipFile(p.toFile())) {
            var meta = zip.getEntry("fabric.mod.json");
            if (meta != null) {
                try (InputStream in = zip.getInputStream(meta)) {
                    var o = Json.object(Json.parse(new String(in.readNBytes(256 * 1024), StandardCharsets.UTF_8)));
                    String id = String.valueOf(o.getOrDefault("id", file));
                    return new Entry(file, id, String.valueOf(o.getOrDefault("name", id)), String.valueOf(o.getOrDefault("version", "?")), enabled);
                }
            }
        } catch (IOException | IllegalArgumentException ignored) {
            // A broken jar is still listed, so it can be switched off.
        }
        return new Entry(file, file, file, "?", enabled);
    }

    public Entry setEnabled(Entry entry, boolean enabled) throws IOException {
        if (entry.enabled() == enabled) return entry;
        if (!enabled && entry.locked()) throw new IllegalStateException(entry.name() + " is required");
        String target = enabled ? entry.file().substring(0, entry.file().length() - OFF.length()) : entry.file() + OFF;
        Path to = dir.resolve(target);
        if (Files.exists(to)) throw new FileAlreadyExistsException(target);
        Files.move(dir.resolve(entry.file()), to);
        return read(to);
    }
}
