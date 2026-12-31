package aether.client.cosmetics;

import aether.core.Json;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Keeps what you wear and the chosen colours between launches. */
public final class Outfits {
	private static Path file;

	public static void load(Path path) {
		file = path;
		Wardrobe.clear();
		Wardrobe.tints().clear();
		if (!Files.exists(path)) return;
		try {
			Map<String, Object> root = Json.object(Json.parse(Files.readString(path)));
			if (root.get("worn") instanceof List<?> worn) {
				for (Object id : worn) {
					Cosmetic c = id instanceof String s ? Wardrobe.byId(s) : null;
					if (c != null) Wardrobe.equip(c);
				}
			}
			if (root.get("tints") instanceof Map<?, ?> tints) {
				tints.forEach((id, n) -> {
					if (n instanceof Number number) Wardrobe.setTint(String.valueOf(id), number.intValue());
				});
			}
		} catch (IOException | IllegalArgumentException e) {
			LoggerFactory.getLogger("aether").error("Could not read the wardrobe", e);
		}
	}

	public static void save() {
		Map<String, Object> root = new LinkedHashMap<>();
		root.put("worn", Wardrobe.outfit().values().stream().map(c -> c.id).toList());
		root.put("tints", Wardrobe.tints());
		try {
			Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
			Files.writeString(tmp, Json.write(root));
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			LoggerFactory.getLogger("aether").error("Could not save the wardrobe", e);
		}
	}
}
