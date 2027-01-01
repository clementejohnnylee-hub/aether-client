package aether.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saved offline player names. Only names are kept, never passwords or tokens. */
public final class Accounts {
	private final Path file;
	private final List<String> names = new ArrayList<>();

	public Accounts(Path file) {
		this.file = file;
		try {
			if (Files.exists(file)) {
				for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
					if (valid(line) && !contains(line)) names.add(line);
				}
			}
		} catch (IOException e) {
			// An unreadable list starts empty.
		}
	}

	/** The names Minecraft accepts: 3 to 16 letters, digits or underscores. */
	public static boolean valid(String name) {
		return name != null && name.matches("[A-Za-z0-9_]{3,16}");
	}

	public List<String> names() {
		return List.copyOf(names);
	}

	private boolean contains(String name) {
		return names.stream().anyMatch(name::equalsIgnoreCase);
	}

	public void add(String name) throws IOException {
		if (!valid(name)) throw new IllegalArgumentException("Use 3 to 16 letters, numbers or _");
		if (contains(name)) throw new IllegalArgumentException("That name is already saved");
		names.add(name);
		save();
	}

	public void remove(String name) throws IOException {
		names.remove(name);
		save();
	}

	private void save() throws IOException {
		if (file.getParent() != null) Files.createDirectories(file.getParent());
		Files.write(file, names, StandardCharsets.UTF_8);
	}
}
