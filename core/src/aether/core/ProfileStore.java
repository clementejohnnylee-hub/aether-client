package aether.core;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.*;

/** Named profiles on disk, crash-safe saving, and copy/paste share codes. */
public final class ProfileStore {
    private static final String PREFIX = "AETHER1:";
    private static final int MAX_BYTES = 64 * 1024;
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9 _-]{1,24}");
    private final Path dir;

    public ProfileStore(Path dir) throws IOException {
        this.dir = Files.createDirectories(dir);
    }

    private Path file(String name) {
        if (!NAME.matcher(name).matches() || name.isBlank()) throw new IllegalArgumentException("Use 1-24 letters, digits, spaces, - or _");
        return dir.resolve(name + ".json");
    }

    public void save(String name, Modules modules) throws IOException {
        Path target = file(name), tmp = dir.resolve(name + ".tmp"), backup = dir.resolve(name + ".bak");
        Files.writeString(tmp, Json.write(Map.of("version", 1, "modules", modules.save())));
        // Keep the last good copy; never let a damaged file replace a good backup.
        if (Files.exists(target) && read(target) != null) Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /** Falls back to the backup if the main file is missing or damaged. */
    public boolean load(String name, Modules modules) {
        for (Path p : new Path[] {file(name), dir.resolve(name + ".bak")}) {
            Map<String, Object> data = read(p);
            if (data != null) { modules.load(data); return true; }
        }
        return false;
    }

    private static Map<String, Object> read(Path p) {
        try {
            if (Files.size(p) > MAX_BYTES) return null;
            return Json.object(Json.object(Json.parse(Files.readString(p))).get("modules"));
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }

    public List<String> list() throws IOException {
        try (var files = Files.list(dir)) {
            return files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5)).filter(n -> NAME.matcher(n).matches()).sorted().toList();
        }
    }

    public void delete(String name) throws IOException {
        Files.deleteIfExists(file(name));
        Files.deleteIfExists(dir.resolve(name + ".bak"));
    }

    public static String export(Modules modules) {
        byte[] json = Json.write(modules.save()).getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (var z = new DeflaterOutputStream(out)) {
            z.write(json);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    /** Applies a shared code. A bad code throws and leaves the current settings untouched. */
    public static void importCode(String code, Modules modules) {
        String c = code.strip();
        if (!c.startsWith(PREFIX) || c.length() > MAX_BYTES) throw new IllegalArgumentException("Not an Aether profile code");
        try (var in = new InflaterInputStream(new ByteArrayInputStream(Base64.getUrlDecoder().decode(c.substring(PREFIX.length()))))) {
            byte[] bytes = in.readNBytes(MAX_BYTES + 1);
            if (bytes.length > MAX_BYTES) throw new IllegalArgumentException("Profile code is too large");
            modules.load(Json.object(Json.parse(new String(bytes, StandardCharsets.UTF_8))));
        } catch (IOException e) {
            throw new IllegalArgumentException("Profile code is damaged", e);
        }
    }
}
