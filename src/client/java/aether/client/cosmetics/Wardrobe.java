package aether.client.cosmetics;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static aether.client.cosmetics.Cosmetic.Anchor.BODY;
import static aether.client.cosmetics.Cosmetic.Anchor.HEAD;
import static aether.client.cosmetics.Cosmetic.Anchor.ROOT;
import static aether.client.cosmetics.Cosmetic.Rarity.COMMON;
import static aether.client.cosmetics.Cosmetic.Rarity.EPIC;
import static aether.client.cosmetics.Cosmetic.Rarity.LEGENDARY;
import static aether.client.cosmetics.Cosmetic.Rarity.RARE;
import static aether.client.cosmetics.Cosmetic.Slot.*;

/** The catalogue, what is equipped and the chosen colours. */
public final class Wardrobe {
	public static final List<Cosmetic> ALL = new ArrayList<>();
	public static final String[] COLOR_NAMES = {"Original", "Red", "Orange", "Gold", "Green", "Aqua", "Blue", "Purple", "Pink", "White", "Shadow", "Rainbow"};
	private static final int[] COLORS = {0, 0xFFE0445A, 0xFFF27C2E, 0xFFF2C14E, 0xFF3FBF6A, 0xFF39D3D3, 0xFF4F8DF7, 0xFF9D6BFF, 0xFFFF7EC0, 0xFFF2F0F7, 0xFF33303F};
	private static final Map<Cosmetic.Slot, Cosmetic> EQUIPPED = new EnumMap<>(Cosmetic.Slot.class);
	private static final Map<String, Integer> TINTS = new HashMap<>();

	static {
		add("wings_phoenix", "Phoenix", "Burning feathers with a golden core.", WINGS, LEGENDARY, 0xFFFF5A1F, BODY, Models::phoenix);
		add("wings_frost", "Frost Blades", "Sharp fans of glowing ice.", WINGS, EPIC, 0xFF7FD8FF, BODY, Models::frost);
		add("wings_fairy", "Pixie Glow", "Tiny bright wings that flutter fast.", WINGS, RARE, 0xFFFF9BE0, BODY, Models::fairy);
		add("wings_void", "Void Reaver", "Black membranes veined with light.", WINGS, LEGENDARY, 0xFFB44CFF, BODY, Models::voidWings);
		add("hat_horns", "Devil Horns", "Curved horns with pale tips.", HAT, RARE, 0xFFC4202C, HEAD, Models::horns);
		add("hat_antlers", "Antlers", "Branching forest antlers.", HAT, EPIC, 0xFFA5794A, HEAD, Models::antlers);
		add("hat_flowers", "Flower Crown", "A ring of small blossoms.", HAT, RARE, 0xFFFF8FB8, HEAD, Models::flowers);
		add("hat_pirate", "Captain Hat", "Gold trim and a tiny skull.", HAT, EPIC, 0xFF24202C, HEAD, Models::pirate);
		add("hat_viking", "Viking Helm", "Iron cap with two big horns.", HAT, EPIC, 0xFF8C93A6, HEAD, Models::viking);
		add("hat_propeller", "Propeller Cap", "It really spins.", HAT, COMMON, 0xFF3FBF6A, HEAD, Models::propeller);
		add("face_ninja", "Ninja Wrap", "Mask and forehead plate.", FACE, RARE, 0xFF22202C, HEAD, Models::ninja);
		add("halo_fire", "Blaze Halo", "A burning ring overhead.", HALO, LEGENDARY, 0xFFFF7A1F, HEAD, Models::fireHalo);
		add("back_katana", "Katana", "Sheathed across your back.", BACK, EPIC, 0xFFC4202C, BODY, Models::katana);
		add("back_tail", "Dragon Tail", "A spined tail that sways.", BACK, LEGENDARY, 0xFF3F8F5A, BODY, Models::tail);
		add("back_guitar", "Guitar", "Carry your own soundtrack.", BACK, RARE, 0xFFC96A2B, BODY, Models::guitar);
		add("fx_notes", "Music Notes", "Colourful notes rising around you.", PARTICLES, RARE, 0xFFFF5C8A, ROOT, Models::notes);
		add("fx_petals", "Sakura Petals", "Soft pink petals falling.", PARTICLES, EPIC, 0xFFFFA8C8, ROOT, Models::petals);
		add("fx_bubbles", "Bubbles", "Floating soap bubbles.", PARTICLES, COMMON, 0xFF9FE6FF, ROOT, Models::bubbles);
		add("fx_bolts", "Static", "Little lightning bolts.", PARTICLES, EPIC, 0xFFFFE23F, ROOT, Models::bolts);
		add("pet_axolotl", "Axolotl", "Pink gills and a wiggly tail.", PET, EPIC, 0xFFFF9DBB, ROOT, Models::axolotl);
		add("pet_penguin", "Waddles", "A penguin that learned to float.", PET, RARE, 0xFF2A2D3E, ROOT, Models::penguin);
		add("pet_cat", "Mochi", "A cat with a curly tail.", PET, RARE, 0xFFE89A4F, ROOT, Models::cat);
		add("pet_ufo", "Tiny UFO", "Visitors with blinking lights.", PET, LEGENDARY, 0xFF5FF2A0, ROOT, Models::ufo);
		add("aura_frost", "Frost Spikes", "Ice crystals around your feet.", AURA, EPIC, 0xFF8FDCFF, ROOT, Models::frostRing);
		add("aura_stars", "Star Orbit", "Stars circling your body.", AURA, LEGENDARY, 0xFFFFD166, ROOT, Models::starOrbit);
		cape("cape_sakura", "Sakura", "Blossoms on a dusk sky.", RARE, 0xFFFF8FB8, false);
		cape("cape_synth", "Synthwave", "A neon grid rushing forward.", LEGENDARY, 0xFFFF3FB4, true);
		cape("cape_ocean", "Tidal", "Rolling waves with white foam.", EPIC, 0xFF1F7FD6, true);
		cape("cape_storm", "Thunder", "Lightning splits a dark sky.", EPIC, 0xFF9FD8FF, true);
		cape("cape_checker", "Racer", "A chequered flag.", COMMON, 0xFFF2F0F7, false);
		add("wings_onyx", "Onyx Wings", "Sleek solid black wings.", WINGS, LEGENDARY, 0xFF17151F, BODY, Models::onyx);
		add("band_red", "Red Bandana", "The classic tied headband.", BANDANA, COMMON, 0xFFC4202C, HEAD, Models::bandPlain);
		add("band_black", "Black Bandana", "Plain, dark and clean.", BANDANA, COMMON, 0xFF1B1A22, HEAD, Models::bandPlain);
		add("band_stripe", "Striped Bandana", "A white stripe all the way round.", BANDANA, RARE, 0xFF2D6CDF, HEAD, Models::bandStripe);
		add("band_star", "Star Bandana", "A bright star on the front.", BANDANA, EPIC, 0xFF6B3FD0, HEAD, Models::bandStar);
		add("band_champion", "Champion Bandana", "Gold trim and a front jewel.", BANDANA, LEGENDARY, 0xFF17151F, HEAD, Models::bandGold);
		add("face_shades", "Shades", "Dark glasses with a glint.", FACE, COMMON, 0xFF14121C, HEAD, Models::shades);
		add("face_respirator", "Neon Respirator", "Filters that pulse with light.", FACE, EPIC, 0xFF39E8FF, HEAD, Models::respirator);
		add("face_beak", "Plague Beak", "A long beak and brass goggles.", FACE, LEGENDARY, 0xFF3A2A22, HEAD, Models::beak);
		add("back_astronaut", "Astronaut Pack", "Air tanks and status lights.", BACK, EPIC, 0xFFE9ECF2, BODY, Models::astronaut);
		add("back_scarf", "Long Scarf", "Trails behind you.", BACK, RARE, 0xFFD0303F, BODY, Models::scarf);
		add("pet_balloon", "Balloon", "Floats on its string beside you.", PET, RARE, 0xFFE0445A, BODY, Models::balloon);
		add("aura_shards", "Night Shards", "Dark blades whipping around you.", AURA, LEGENDARY, 0xFF14101C, ROOT, Models::shards);
		cape("cape_black", "Solid Black", "A clean black cloak.", COMMON, 0xFF101014, false);
		cape("cape_white", "Solid White", "A clean white cloak.", COMMON, 0xFFF2F0F7, false);
		cape("cape_fade", "Ember Fade", "Dark at the top, burning below.", RARE, 0xFFFF6A1F, false);
		cape("cape_crescent", "Crescent", "A thin moon on deep blue.", EPIC, 0xFFF4E7B0, false);
		cape("cape_royal", "Royal", "Crimson with a gold border.", EPIC, 0xFF9E1B32, false);
	}

	private static void add(String id, String name, String description, Cosmetic.Slot slot, Cosmetic.Rarity rarity, int color,
			Cosmetic.Anchor anchor, Cosmetic.Model model) {
		ALL.add(new Cosmetic(id, name, description, slot, rarity, color, anchor, true, model));
	}

	private static void cape(String id, String name, String description, Cosmetic.Rarity rarity, int color, boolean animated) {
		ALL.add(new Cosmetic(id, name, description, CAPE, rarity, color, BODY, animated, null));
	}

	public static Cosmetic byId(String id) {
		for (Cosmetic c : ALL) if (c.id.equals(id)) return c;
		return null;
	}

	public static Cosmetic equipped(Cosmetic.Slot slot) {
		return EQUIPPED.get(slot);
	}

	public static boolean isEquipped(Cosmetic c) {
		return EQUIPPED.get(c.slot) == c;
	}

	public static void equip(Cosmetic c) {
		EQUIPPED.put(c.slot, c);
	}

	public static void unequip(Cosmetic.Slot slot) {
		EQUIPPED.remove(slot);
	}

	public static void clear() {
		EQUIPPED.clear();
	}

	/** A copy of what is worn now. */
	public static Map<Cosmetic.Slot, Cosmetic> outfit() {
		Map<Cosmetic.Slot, Cosmetic> copy = new EnumMap<>(Cosmetic.Slot.class);
		copy.putAll(EQUIPPED);
		return copy;
	}

	public static int tintIndex(Cosmetic c) {
		return TINTS.getOrDefault(c.id, 0);
	}

	public static void setTint(String id, int index) {
		TINTS.put(id, Math.floorMod(index, COLOR_NAMES.length));
	}

	public static Map<String, Integer> tints() {
		return TINTS;
	}

	/** The colour a cosmetic is drawn with right now. */
	public static int color(Cosmetic c) {
		int i = tintIndex(c);
		if (i == 0) return c.color;
		if (i < COLORS.length) return COLORS[i];
		return 0xFF000000 | net.minecraft.util.Mth.hsvToRgb((System.currentTimeMillis() % 4000) / 4000f, 0.65f, 1f);
	}

	/** Rainbow capes change colour in steps, so only a few textures are made. */
	public static int capeColor(Cosmetic c) {
		if (tintIndex(c) < COLORS.length) return color(c);
		return 0xFF000000 | net.minecraft.util.Mth.hsvToRgb((int) (System.currentTimeMillis() % 4800 / 600) / 8f, 0.65f, 1f);
	}

	public static double time() {
		return (System.nanoTime() / 1_000_000L % 3_600_000L) / 1000.0;
	}
}
