package aether.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saved places, kept apart for each world or server and dimension. */
public final class Waypoints {
    public record Point(String world, String dimension, String name, int x, int y, int z) {}

    private final Path file;
    private final List<Point> points = new ArrayList<>();

    public Waypoints(Path file) {
        this.file = file;
        try {
            if (!Files.exists(file)) return;
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p = line.split("\t");
                if (p.length != 6) continue;
                try {
                    points.add(new Point(p[0], p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5])));
                } catch (NumberFormatException e) {
                    // A damaged line is skipped.
                }
            }
        } catch (IOException e) {
            // An unreadable file starts empty.
        }
    }

    public List<Point> in(String world, String dimension) {
        return points.stream().filter(p -> p.world().equals(world) && p.dimension().equals(dimension)).toList();
    }

    public Point add(String world, String dimension, int x, int y, int z) throws IOException {
        List<Point> here = in(world, dimension);
        int n = 1;
        while (named(here, "Point " + n)) n++;
        Point p = new Point(world.replaceAll("[\t\r\n]", " "), dimension, "Point " + n, x, y, z);
        points.add(p);
        save();
        return p;
    }

    private static boolean named(List<Point> list, String name) {
        return list.stream().anyMatch(p -> p.name().equals(name));
    }

    public void remove(Point point) throws IOException {
        points.remove(point);
        save();
    }

    private void save() throws IOException {
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        List<String> lines = points.stream().map(p -> String.join("\t", p.world(), p.dimension(), p.name(),
                String.valueOf(p.x()), String.valueOf(p.y()), String.valueOf(p.z()))).toList();
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
