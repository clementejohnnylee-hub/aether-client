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
		add("wings_angel", "Angel Wings", "Soft white feathers.", WINGS, LEGENDARY, 0xFFF4F1EA, BODY, MoreModels::angel);
		add("wings_bat", "Bat Wings", "Small, fast and spooky.", WINGS, RARE, 0xFF4A2A55, BODY, MoreModels::bat);
		add("wings_butterfly", "Butterfly", "Broad patterned wings.", WINGS, EPIC, 0xFFFF8A2A, BODY, MoreModels::butterfly);
		add("wings_mecha", "Mecha Wings", "Glowing metal blades.", WINGS, LEGENDARY, 0xFF39E8FF, BODY, MoreModels::mecha);
		add("wings_leaf", "Leaf Wings", "Grown in the forest.", WINGS, RARE, 0xFF3F9F4A, BODY, MoreModels::leaf);
		add("hat_crown", "Royal Crown", "Gold points and a ruby.", HAT, LEGENDARY, 0xFFF2C14E, HEAD, MoreModels::crown);
		add("hat_tophat", "Top Hat", "Very formal.", HAT, RARE, 0xFF1B1A22, HEAD, MoreModels::topHat);
		add("hat_wizard", "Wizard Hat", "A bent tip and a star.", HAT, EPIC, 0xFF4B3AA8, HEAD, MoreModels::wizard);
		add("hat_santa", "Santa Hat", "Holiday red.", HAT, RARE, 0xFFC4202C, HEAD, MoreModels::santa);
		add("hat_cat", "Cat Ears", "Two pointy ears.", HAT, COMMON, 0xFF1B1A22, HEAD, MoreModels::catEars);
		add("hat_bunny", "Bunny Ears", "Long and floppy.", HAT, RARE, 0xFFF4F1EA, HEAD, MoreModels::bunnyEars);
		add("hat_headphones", "Headphones", "Big padded cups.", HAT, RARE, 0xFFE0445A, HEAD, MoreModels::headphones);
		add("hat_mushroom", "Mushroom Cap", "Spotted and round.", HAT, EPIC, 0xFFD6362F, HEAD, MoreModels::mushroom);
		add("halo_angel", "Angel Halo", "A calm golden ring.", HALO, EPIC, 0xFFFFE27A, HEAD, MoreModels::angelHalo);
		add("face_glasses", "Round Specs", "Thin square frames.", FACE, COMMON, 0xFF2A2A36, HEAD, MoreModels::glasses);
		add("face_visor", "Cyber Visor", "A scanning light strip.", FACE, LEGENDARY, 0xFFFF3FB4, HEAD, MoreModels::visor);
		add("face_moustache", "Moustache", "Distinguished.", FACE, COMMON, 0xFF4A2F1D, HEAD, MoreModels::moustache);
		add("face_clown", "Clown Nose", "Honk.", FACE, COMMON, 0xFFE0445A, HEAD, MoreModels::clownNose);
		add("face_fox", "Fox Mask", "Festival mask.", FACE, EPIC, 0xFFE8702A, HEAD, MoreModels::foxMask);
		add("band_green", "Green Bandana", "A tied headband.", BANDANA, COMMON, 0xFF2F8F4A, HEAD, Models::bandPlain);
		add("band_pink", "Pink Bandana", "A tied headband.", BANDANA, COMMON, 0xFFFF6FB0, HEAD, Models::bandPlain);
		add("band_orange", "Orange Stripe", "A tied headband.", BANDANA, RARE, 0xFFF27C2E, HEAD, Models::bandStripe);
		add("band_aqua", "Aqua Star", "A tied headband.", BANDANA, EPIC, 0xFF1FA8B8, HEAD, Models::bandStar);
		add("band_crimson", "Crimson Champion", "A tied headband.", BANDANA, LEGENDARY, 0xFF7A1024, HEAD, Models::bandGold);
		add("back_pack", "Backpack", "Pockets and a buckle.", BACK, COMMON, 0xFF2D6CDF, BODY, MoreModels::backpack);
		add("back_sword", "Great Sword", "Too big to swing.", BACK, LEGENDARY, 0xFF9FB4C8, BODY, MoreModels::greatSword);
		add("back_shield", "Star Shield", "Guards your back.", BACK, EPIC, 0xFF9E1B32, BODY, MoreModels::shield);
		add("back_jetpack", "Jetpack", "Flames included.", BACK, LEGENDARY, 0xFFC7CCD8, BODY, MoreModels::jetpack);
		add("back_bowtie", "Bow Tie", "Smart and small.", BACK, COMMON, 0xFFC4202C, BODY, MoreModels::bowTie);
		add("pet_slime", "Jelly", "A bouncy cube friend.", PET, RARE, 0xFF5FD36A, ROOT, MoreModels::slime);
		add("pet_ghost", "Boo", "A friendly ghost.", PET, EPIC, 0xFFDDE8FF, ROOT, MoreModels::ghost);
		add("pet_bee", "Buzz", "A chubby little bee.", PET, RARE, 0xFFFFC93F, ROOT, MoreModels::bee);
		add("pet_bird", "Pip", "A fluttering bird.", PET, RARE, 0xFF3A9BE0, ROOT, MoreModels::bird);
		add("pet_drone", "Scout Drone", "Four spinning rotors.", PET, LEGENDARY, 0xFFFF4F5E, ROOT, MoreModels::drone);
		add("fx_hearts", "Hearts", "Rising hearts.", PARTICLES, RARE, 0xFFFF4F78, ROOT, MoreModels::hearts);
		add("fx_snow", "Snowfall", "Gentle flakes.", PARTICLES, RARE, 0xFFEAF6FF, ROOT, MoreModels::snow);
		add("fx_embers", "Embers", "Sparks drifting up.", PARTICLES, EPIC, 0xFFFF6A1F, ROOT, MoreModels::embers);
		add("fx_leaves", "Falling Leaves", "Autumn around you.", PARTICLES, COMMON, 0xFFC9772B, ROOT, MoreModels::leaves);
		add("aura_rainbow", "Rainbow Ring", "Six colours at your feet.", AURA, LEGENDARY, 0xFFFF7EC0, ROOT, MoreModels::rainbowRing);
		add("aura_orbs", "Comet Orbs", "Three orbs with trails.", AURA, EPIC, 0xFF7FD8FF, ROOT, MoreModels::orbs);
		cape("cape_galaxy", "Galaxy", "A swirl of stars.", LEGENDARY, 0xFF9D6BFF, true);
		cape("cape_flame", "Wildfire", "Flames that climb.", LEGENDARY, 0xFFFF6A1F, true);
		cape("cape_matrix", "Code Rain", "Falling green code.", EPIC, 0xFF3FE06A, true);
		cape("cape_pulse", "Pulse Rings", "Rings spreading out.", EPIC, 0xFF39E8FF, true);
		cape("cape_aurora", "Aurora", "Northern lights.", LEGENDARY, 0xFF5FF2A0, true);
		cape("cape_stripes", "Racing Stripes", "Two bold stripes.", COMMON, 0xFFC4202C, false);
		cape("cape_camo", "Camo", "Woodland patches.", RARE, 0xFF5C7A3A, false);
		cape("cape_heart", "Heartfelt", "One big heart.", RARE, 0xFFFF4F78, false);
		cape("cape_star", "Gold Star", "A star on midnight.", EPIC, 0xFFF2C14E, false);
		cape("cape_mountain", "Summit", "Peaks at sunset.", EPIC, 0xFFFF8A5A, false);
		cape("cape_red", "Solid Red", "A clean red cloak.", COMMON, 0xFFC4202C, false);
		cape("cape_blue", "Solid Blue", "A clean blue cloak.", COMMON, 0xFF2D6CDF, false);
		cape("cape_green", "Solid Green", "A clean green cloak.", COMMON, 0xFF2F8F4A, false);
		cape("cape_purple", "Solid Purple", "A clean purple cloak.", COMMON, 0xFF6B3FD0, false);
		cape("cape_pink", "Solid Pink", "A clean pink cloak.", COMMON, 0xFFFF6FB0, false);

		// Saturn Client's collection.
		add("sat_wings_seraph", "Seraph Wings", "Layered white feathers that beat slowly.", WINGS, LEGENDARY, 0xFFF3F2FF, BODY, SaturnModels::seraph);
		add("sat_wings_demon", "Nether Wings", "Torn crimson skin on black bone.", WINGS, EPIC, 0xFFA3202F, BODY, SaturnModels::demon);
		add("sat_wings_dragon", "Elder Dragon", "Huge spined wings with three long fingers.", WINGS, LEGENDARY, 0xFF5B3A9E, BODY, SaturnModels::dragon);
		add("sat_wings_monarch", "Monarch", "Quick butterfly wings with pearl spots.", WINGS, RARE, 0xFFF28C28, BODY, SaturnModels::butterfly);
		add("sat_wings_clockwork", "Clockwork", "Steel blades driven by turning gears.", WINGS, EPIC, 0xFF39D3D3, BODY, SaturnModels::clockwork);
		add("sat_wings_aurora", "Aurora Shards", "Floating crystals that glow in the dark.", WINGS, LEGENDARY, 0xFF5FE3C0, BODY, SaturnModels::aurora);
		add("sat_hat_crown", "Ring Crown", "A jewelled crown for the outer planets.", HAT, LEGENDARY, 0xFFF2C14E, HEAD, SaturnModels::crown);
		add("sat_hat_beanie", "Cozy Beanie", "Ribbed wool with a soft pompom.", HAT, COMMON, 0xFFC4455A, HEAD, SaturnModels::beanie);
		add("sat_hat_tophat", "Top Hat II", "Tilted, banded and very proper.", HAT, RARE, 0xFF23212E, HEAD, SaturnModels::topHat);
		add("sat_hat_headphones", "Beat Phones", "Headphones with rings that pulse.", HAT, RARE, 0xFF9D6BFF, HEAD, SaturnModels::headphones);
		add("sat_hat_cat", "Cat Ears II", "Ears that twitch now and then.", HAT, COMMON, 0xFF2E2A36, HEAD, SaturnModels::catEars);
		add("sat_hat_bunny", "Bunny Ears II", "Tall floppy ears.", HAT, COMMON, 0xFFF4F1F6, HEAD, SaturnModels::bunnyEars);
		add("sat_hat_knight", "Knight Helm", "Open steel helm with a waving plume.", HAT, EPIC, 0xFFA8AFC0, HEAD, SaturnModels::knightHelm);
		add("sat_hat_witch", "Witch Hat", "A crooked hat with a lucky charm.", HAT, EPIC, 0xFF2C2440, HEAD, SaturnModels::witchHat);
		add("sat_hat_santa", "Holiday Hat", "Warm red with a bouncing tip.", HAT, RARE, 0xFFD0303F, HEAD, SaturnModels::santaHat);
		cape("sat_cape_saturn", "Saturn", "The ringed planet on deep space.", COMMON, 0xFFF7E7B8, false);
		cape("sat_cape_nebula", "Nebula", "Violet clouds and pinprick stars.", COMMON, 0xFF7597DE, false);
		cape("sat_cape_sunset", "Sunset", "A sun sinking into dusk.", COMMON, 0xFFFF512F, false);
		cape("sat_cape_emerald", "Emerald", "Bold diagonal stripes.", COMMON, 0xFF0F9B6C, false);
		cape("sat_cape_midnight", "Midnight", "Black with a bright trim.", COMMON, 0xFF5599FF, false);
		cape("sat_cape_eclipse", "Eclipse", "A moon across a burning sun.", RARE, 0xFFFFC46B, false);
		cape("sat_cape_titan", "Titan", "Orange hills under a pale sun.", RARE, 0xFFD9923F, false);
		cape("sat_cape_galaxy", "Galaxy Flow", "A spiral galaxy that keeps turning.", LEGENDARY, 0xFF8B5CF6, true);
		cape("sat_cape_lava", "Magma", "Molten cracks that flow.", EPIC, 0xFFF2561D, true);
		cape("sat_cape_aurora", "Northern Lights", "Ribbons of light in motion.", EPIC, 0xFF3CE8A0, true);
		cape("sat_cape_rain", "Code Rain II", "Falling green symbols.", EPIC, 0xFF35E06B, true);
		cape("sat_cape_hole_white", "Black Hole White", "A white-hot disc round a dark centre.", EPIC, 0xFFECEAF5, false);
		cape("sat_cape_hole_ember", "Black Hole Ember", "The same pull, burning orange.", EPIC, 0xFFFF5A24, false);
		cape("sat_cape_frame", "Crimson Frame", "A red border and diamond on black.", RARE, 0xFFE0242F, false);
		cape("sat_cape_glitch", "Glitch", "Torn slices of colour that jump about.", EPIC, 0xFFFF4FD0, true);
		cape("sat_cape_void", "Void Stars", "Specks of light in the dark.", RARE, 0xFF9C6BE0, false);
		cape("sat_cape_burgundy", "Cross of Burgundy", "A ragged red cross on white.", COMMON, 0xFFC4202C, false);
		cape("sat_cape_spain", "Spain", "Red and gold stripes.", COMMON, 0xFFC60B1E, false);
		add("sat_fx_hearts", "Hearts II", "Hearts drifting up around you.", PARTICLES, RARE, 0xFFFF5C8A, ROOT, SaturnModels::hearts);
		add("sat_fx_stars", "Stardust", "Little five-pointed stars.", PARTICLES, RARE, 0xFFF2CE7E, ROOT, SaturnModels::stars);
		add("sat_fx_flames", "Embers II", "Rising sparks of fire.", PARTICLES, EPIC, 0xFFFF7A1F, ROOT, SaturnModels::flames);
		add("sat_fx_sparkles", "Sparkles", "Bright four-point glints.", PARTICLES, COMMON, 0xFF8FE6FF, ROOT, SaturnModels::sparkles);
		add("sat_fx_magic", "Arcane Spiral", "Two trails of magic circling you.", PARTICLES, LEGENDARY, 0xFFB06CFF, ROOT, SaturnModels::magic);
		add("sat_fx_snow", "Snowfall II", "Your own gentle snow.", PARTICLES, COMMON, 0xFFEAF6FF, ROOT, SaturnModels::snow);
		add("sat_pet_saturn", "Mini Saturn", "A tiny ringed friend.", PET, LEGENDARY, 0xFFDDB97A, ROOT, SaturnModels::petSaturn);
		add("sat_pet_slime", "Bouncy Slime", "Hops along beside you.", PET, COMMON, 0xFF6FD35A, ROOT, SaturnModels::petSlime);
		add("sat_pet_ghost", "Boo II", "A friendly floating ghost.", PET, RARE, 0xFFEDEBFA, ROOT, SaturnModels::petGhost);
		add("sat_pet_bee", "Buzz II", "A very busy bee.", PET, RARE, 0xFFF5C23B, ROOT, SaturnModels::petBee);
		add("sat_pet_fox", "Fox Kit", "Wags its tail as it floats.", PET, EPIC, 0xFFE8772E, ROOT, SaturnModels::petFox);
		add("sat_pet_dragon", "Baby Dragon", "Small wings, big attitude.", PET, LEGENDARY, 0xFF7A4FD0, ROOT, SaturnModels::petDragon);
		add("sat_pet_bird", "Shoulder Chirp", "Perches on your shoulder and hops.", PET, RARE, 0xFF3FA9E8, BODY, SaturnModels::shoulderBird);
		add("sat_pet_shoulderfox", "Shoulder Fox", "A pocket fox riding along.", PET, EPIC, 0xFFE8772E, BODY, SaturnModels::shoulderFox);
		add("sat_back_swords", "Twin Blades", "Crossed swords with glowing cores.", BACK, EPIC, 0xFF5FD8FF, BODY, SaturnModels::swords);
		add("sat_back_pack", "Explorer Pack", "Backpack with a bedroll.", BACK, COMMON, 0xFF9A6236, BODY, SaturnModels::backpack);
		add("sat_back_shield", "Saturn Guard", "A shield bearing the ringed crest.", BACK, RARE, 0xFF31407A, BODY, SaturnModels::shield);
		add("sat_back_jetpack", "Jetpack II", "Twin boosters with live flames.", BACK, EPIC, 0xFFD0453C, BODY, SaturnModels::jetpack);
		add("sat_back_crystals", "Orbit Crystals", "Gems that hover behind you.", BACK, LEGENDARY, 0xFFB06CFF, BODY, SaturnModels::crystals);
		add("sat_face_kitsune", "Kitsune Mask", "Painted fox spirit mask.", FACE, EPIC, 0xFFD6303F, HEAD, SaturnModels::kitsune);
		add("sat_face_visor", "Neon Visor", "A scanning light bar.", FACE, RARE, 0xFF39E8FF, HEAD, SaturnModels::visor);
		add("sat_face_bandana", "Face Bandana", "Tied over nose and mouth.", FACE, COMMON, 0xFFB0303C, HEAD, SaturnModels::bandana);
		add("sat_hat_headband", "Tail Bandana", "A headband with two loose ends.", HAT, RARE, 0xFF2D6CDF, HEAD, SaturnModels::headband);
		add("sat_face_glasses", "Round Specs II", "Thin round glasses.", FACE, COMMON, 0xFFC9A465, HEAD, SaturnModels::glasses);
		add("sat_halo_angel", "Halo", "A floating ring of light.", HALO, RARE, 0xFFFFE08A, HEAD, SaturnModels::angelHalo);
		add("sat_halo_saturn", "Saturn Ring", "Rings and a moon around your head.", HALO, LEGENDARY, 0xFFF2CE7E, HEAD, SaturnModels::saturnRing);
		add("sat_halo_stars", "Star Circlet", "Six stars that circle above.", HALO, EPIC, 0xFFFFE680, HEAD, SaturnModels::starCrown);
		add("sat_aura_flame", "Inferno Aura", "Flames circling your feet.", AURA, EPIC, 0xFFFF6A1F, ROOT, SaturnModels::flameAura);
		add("sat_aura_runes", "Rune Circle", "An ancient seal under you.", AURA, LEGENDARY, 0xFF7FB8FF, ROOT, SaturnModels::runeCircle);
		add("sat_aura_storm", "Storm Orbs", "Orbs trailing lightning.", AURA, EPIC, 0xFF8CD8FF, ROOT, SaturnModels::lightning);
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
