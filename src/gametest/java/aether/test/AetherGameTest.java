package aether.test;

import aether.client.AetherClient;
import aether.client.gui.AccountsScreen;
import aether.client.gui.AetherScreen;
import aether.client.cosmetics.Mesh;
import aether.client.cosmetics.Thumbnails;
import aether.client.gui.EmoteWheelScreen;
import aether.client.gui.HudEditorScreen;
import aether.client.gui.KeybindsScreen;
import aether.client.gui.ModFilesScreen;
import aether.client.gui.ModsScreen;
import aether.client.gui.ProfilesScreen;
import aether.client.gui.SettingsScreen;
import aether.client.gui.TitleMenuScreen;
import aether.core.Module;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import aether.client.Emotes;
import aether.client.Tweaks;
import aether.client.Visuals;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import aether.client.gui.ScreenshotsScreen;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import aether.client.gui.WaypointsScreen;
import aether.client.cosmetics.Outfits;
import aether.client.cosmetics.Wardrobe;
import aether.client.gui.WardrobeScreen;
import java.util.Locale;
import net.minecraft.client.gui.screens.TitleScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Uses the client the way a player would and checks that each action has an effect. */
public class AetherGameTest implements FabricClientGameTest {
	private ClientGameTestContext context;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		context.runOnClient(mc -> AetherClient.MODULES.all().forEach(Module::reset));
		context.waitTicks(40);
		check("the Aether main menu replaces the title screen", mc -> mc.screen instanceof TitleMenuScreen);
		context.takeScreenshot("title");
		click("mods");
		check("title button opens the Mods Menu", mc -> mc.screen instanceof ModsScreen);
		click("search");
		for (String key : new String[] {"kb:z", "kb:o", "kb:o", "kb:m"}) click(key);
		context.takeScreenshot("keyboard-search");
		context.runOnClient(mc -> {
			if (((ModsScreen) mc.screen).centre("set:zoom") == null || ((ModsScreen) mc.screen).centre("set:fps") != null) {
				throw new AssertionError("Typing on the on-screen keyboard did not filter the mods");
			}
		});
		for (int i = 0; i < 4; i++) click("kb:erase");
		click("kb:done");
		click("back");
		click("single");
		context.waitTicks(20);
		check("Singleplayer opens the world list or world creation", mc -> !(mc.screen instanceof TitleMenuScreen));
		context.takeScreenshot("aether-sky");
		context.setScreen(TitleMenuScreen::new);
		context.waitTicks(5);
		click("multi");
		check("Multiplayer opens", mc -> !(mc.screen instanceof TitleMenuScreen));
		context.setScreen(TitleMenuScreen::new);
		context.waitTicks(5);
		click("account");
		check("the name chip opens Accounts", mc -> mc.screen instanceof AccountsScreen);
		context.getInput().typeChars("Alex_PH");
		click("add");
		click("use:Alex_PH");
		check("an offline name can be picked", mc -> mc.getUser().getName().equals("Alex_PH"));
		context.takeScreenshot("accounts");
		context.setScreen(TitleMenuScreen::new);
		context.waitTicks(5);
		click("options");
		check("the gear opens Aether settings", mc -> mc.screen instanceof aether.client.gui.MenuScreen);
		context.takeScreenshot("settings-general");
		click("menu:Performance");
		click("boost:TURBO");
		check("a preset in Settings applies", mc -> mc.options.renderDistance().get() == 6);
		context.takeScreenshot("settings-performance");
		click("menu:Controls");
		context.takeScreenshot("settings-controls");
		click("menu:General");
		click("module:badge");
		check("a switch in Settings changes it", mc -> !AetherClient.module("badge").enabled);
		click("module:badge");
		context.setScreen(() -> new AccountsScreen(null));
		click("use-launcher");
		click("name");
		for (String key : new String[] {"kb:shift", "kb:s", "kb:a", "kb:m", "kb:x", "kb:erase"}) click(key);
		context.takeScreenshot("keyboard-accounts");
		click("kb:done");
		check("a name tapped on the on-screen keyboard is added and used", mc -> mc.getUser().getName().equals("Sam"));
		click("use-launcher");
		check("the launcher account can be restored", mc -> !mc.getUser().getName().equals("Alex_PH"));
		click("use:Alex_PH");
		context.setScreen(TitleMenuScreen::new);
		context.waitTicks(5);
		click("language");
		check("Language opens", mc -> mc.screen instanceof LanguageSelectScreen);
		context.setScreen(TitleMenuScreen::new);
		context.waitTicks(5);
		click("options");
		check("the gear opens settings", mc -> mc.screen instanceof aether.client.gui.MenuScreen);
		context.runOnClient(mc -> AetherClient.customTitle = false);
		context.setScreen(TitleScreen::new);
		context.waitTicks(5);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			var input = context.getInput();
			context.waitTicks(10);
			context.takeScreenshot("hud-defaults");
			check("the world uses the chosen name", mc -> mc.player.getGameProfile().name().equals("Alex_PH"));

			input.pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
			context.waitTicks(10);
			check("Right Shift opens the HUD layout", mc -> mc.screen instanceof HudEditorScreen);
			context.takeScreenshot("hub");
			click("Mods");
			check("the MODS button opens the Mods Menu", mc -> mc.screen instanceof ModsScreen);
			context.takeScreenshot("mods");
			click("mod:keystrokes");
			check("card enables Keystrokes", mc -> on("keystrokes"));
			click("mod:keystrokes");
			check("card disables Keystrokes", mc -> !on("keystrokes"));
			click("tab:PvP");
			check("PvP tab shows the crosshair", mc -> screen(mc).centre("mod:crosshair") != null && screen(mc).centre("mod:fps") == null);
			click("tab:All");
			input.typeChars("zoom");
			context.waitTicks(5);
			check("search filters the cards", mc -> screen(mc).centre("mod:zoom") != null && screen(mc).centre("mod:fps") == null);

			click("set:zoom");
			check("Edit opens settings", mc -> mc.screen instanceof SettingsScreen);
			click("opt:smooth");
			check("toggle setting changes", mc -> !AetherClient.module("zoom").setting("smooth").on());
			click("opt:factor");
			check("slider sets the middle value", mc -> Math.abs(AetherClient.module("zoom").setting("factor").number() - 5.75) < 0.5);
			context.takeScreenshot("settings");
			click("reset");
			check("reset restores defaults", mc -> AetherClient.module("zoom").setting("factor").number() == 4);
			click("back");

			context.setScreen(() -> null);
			context.waitTicks(10);
			context.takeScreenshot("zoom-off");
			input.holdKey(GLFW.GLFW_KEY_C);
			context.waitTicks(20);
			check("holding the zoom key zooms", mc -> AetherClient.isZooming() && AetherClient.zoomDivisor() > 2);
			context.takeScreenshot("zoom-on");
			input.releaseKey(GLFW.GLFW_KEY_C);
			context.waitTicks(20);
			check("releasing stops zooming", mc -> !AetherClient.isZooming());

			input.pressKey(o -> o.keyUse);
			input.pressKey(o -> o.keyUse);
			check("CPS counts clicks", mc -> AetherClient.RIGHT.cps(System.currentTimeMillis()) >= 1);

			context.runOnClient(mc -> {
				AetherClient.MODULES.all().forEach(m -> m.enabled = true);
				AetherClient.module("zoom").setting("smooth").set(true);
			});
			world.getServer().runCommand("item replace entity @a armor.head with diamond_helmet");
			world.getServer().runCommand("item replace entity @a armor.chest with iron_chestplate");
			world.getServer().runCommand("effect give @a speed 90 1");
			input.holdKey(o -> o.keyUp);
			context.waitTicks(10);
			context.takeScreenshot("hud-all");
			check("Toggle Sprint sets the game's toggle option", mc -> mc.options.toggleSprint().get());
			input.releaseKey(o -> o.keyUp);
			context.runOnClient(mc -> AetherClient.module("sprint").enabled = false);
			context.waitTicks(3);
			check("switching it off restores the option", mc -> !mc.options.toggleSprint().get());

			context.setScreen(() -> new HudEditorScreen(null));
			context.waitTicks(5);
			int[] box = context.computeOnClient(mc -> ((HudEditorScreen) mc.screen).box("fps").clone());
			cursor(box[0] + box[2] / 2.0, box[1] + box[3] / 2.0);
			input.holdMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
			context.waitTicks(2);
			cursor(box[0] + 120, box[1] + 60);
			input.releaseMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
			context.waitTicks(3);
			check("dragging moves a HUD mod", mc -> AetherClient.module("fps").hud.fx > 0.1 && AetherClient.module("fps").hud.fy > 0.1);
			int[] moved = context.computeOnClient(mc -> ((HudEditorScreen) mc.screen).box("fps").clone());
			cursor(moved[0] + moved[2], moved[1] + moved[3]);
			input.holdMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
			context.waitTicks(2);
			cursor(moved[0] + moved[2] * 2.0, moved[1] + moved[3] * 2.0);
			input.releaseMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
			context.waitTicks(3);
			check("corner handle resizes it", mc -> AetherClient.module("fps").hud.scale > 1.5);
			context.takeScreenshot("hud-editor");

			context.setScreen(() -> new ProfilesScreen(null));
			context.waitTicks(5);
			click("copy");
			check("share code is copied", mc -> mc.keyboardHandler.getClipboard().startsWith("AETHER1:"));
			context.runOnClient(mc -> AetherClient.module("fps").hud.reset());
			click("paste");
			check("importing the code restores the layout", mc -> AetherClient.module("fps").hud.scale > 1.5);
			context.takeScreenshot("profiles");

			context.setScreen(() -> new ProfilesScreen(null));
			context.waitTicks(5);
			input.typeChars("pvp");
			click("save");
			check("Save creates a profile", mc -> screen(mc).centre("load:pvp") != null);
			context.runOnClient(mc -> AetherClient.module("fps").enabled = false);
			context.setScreen(() -> new ModsScreen(null));
			context.waitTicks(5);
			click("side:pvp");
			check("the sidebar loads a profile", mc -> on("fps"));
			context.takeScreenshot("mods-profiles");
			context.runOnClient(mc -> AetherClient.module("fps").enabled = false);
			context.setScreen(() -> new ProfilesScreen(null));
			context.waitTicks(5);
			click("load:pvp");
			check("Load brings the profile back", mc -> on("fps"));
			context.takeScreenshot("profiles-saved");
			click("delete:pvp");
			check("Delete removes it", mc -> screen(mc).centre("load:pvp") == null);

			// The Aether button on the pause screen, for touch players.
			context.setScreen(() -> new PauseScreen(true));
			context.waitTicks(5);
			int guiWidth = context.computeOnClient(mc -> mc.screen.width);
			cursor(guiWidth - 34, 14);
			input.pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
			context.waitTicks(5);
			check("pause screen button opens the Mods Menu", mc -> mc.screen instanceof ModsScreen);
			click("page:HUD Editor");
			check("the menu opens the HUD editor", mc -> mc.screen instanceof HudEditorScreen);

			context.setScreen(() -> new KeybindsScreen(null));
			context.waitTicks(5);
			click("key:1");
			input.pressKey(GLFW.GLFW_KEY_V);
			context.waitTicks(3);
			check("zoom can be rebound", mc -> AetherClient.zoomKey.saveString().equals("key.keyboard.v"));
			context.takeScreenshot("keybinds");
			click("defaults");
			check("keys reset", mc -> AetherClient.zoomKey.isDefault());

			Path jar = FabricLoader.getInstance().getGameDir().resolve("mods/zz-sample.jar");
			writeSampleMod(jar);
			wardrobe(input, world);
			context.setScreen(() -> new ModFilesScreen(null));
			context.waitTicks(5);
			click("file:sample");
			check("a mod file can be switched off", mc -> Files.exists(jar.resolveSibling("zz-sample.jar.disabled")));
			click("file:sample");
			check("and back on", mc -> Files.exists(jar));
			context.takeScreenshot("mod-files");
			context.setScreen(() -> null);
			context.waitTicks(5);
		}
	}

	private void wardrobe(TestInput input, TestSingleplayerContext world) {
		context.runOnClient(mc -> {
			Wardrobe.clear();
			AetherClient.MODULES.all().forEach(m -> m.enabled = false);
			mc.gui.getChat().clearMessages(false);
			mc.getToastManager().clear();
		});
		context.setScreen(() -> new HudEditorScreen(null));
		context.waitTicks(5);
		click("Wardrobe");
		check("the layout screen opens cosmetics", mc -> mc.screen instanceof WardrobeScreen);
		for (String[] pick : new String[][] {{"Cloaks", "cape_synth"}, {"Wings", "wings_onyx"}, {"Hats", "hat_pirate"}, {"Bandanas", "band_champion"},
				{"Masks", "face_respirator"}, {"Auras", "aura_shards"}, {"Pets", "pet_axolotl"}, {"Bodywear", "back_katana"}}) {
			click("cat:" + pick[0]);
			click("item:" + pick[1]);
			click("equip");
			check(pick[0] + " item can be equipped", mc -> Wardrobe.isEquipped(Wardrobe.byId(pick[1])));
			context.takeScreenshot("wardrobe-" + pick[0].toLowerCase(Locale.ROOT));
			context.runOnClient(mc -> mc.screen.mouseScrolled(mc.screen.width / 2.0, mc.screen.height / 2.0, 0, -100));
			context.waitTicks(5);
			context.takeScreenshot("bottom-" + pick[0].toLowerCase(Locale.ROOT));
		}
		// Build and draw every item once, so a broken model or picture fails here.
		context.runOnClient(mc -> Wardrobe.ALL.forEach(item -> {
			item.build(new Mesh(), 1.7, item.color);
			Thumbnails.of(item, 48);
		}));
		click("colour");
		check("colour changes", mc -> Wardrobe.tintIndex(Wardrobe.byId("back_katana")) == 1);
		float before = context.computeOnClient(mc -> ((WardrobeScreen) mc.screen).spin());
		click("turn");
		check("Turn rotates the preview", mc -> ((WardrobeScreen) mc.screen).spin() != before);
		context.runOnClient(mc -> Outfits.load(FabricLoader.getInstance().getConfigDir().resolve("aether/wardrobe.v1.json")));
		check("outfit and colour survive a reload", mc -> Wardrobe.outfit().size() == 8 && Wardrobe.tintIndex(Wardrobe.byId("back_katana")) == 1);

		context.setScreen(() -> null);
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		context.waitTicks(20);
		context.takeScreenshot("worn-back");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		context.waitTicks(10);
		context.takeScreenshot("worn-front");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));

		context.setScreen(() -> new WardrobeScreen(null));
		context.waitTicks(5);
		click("cat:Emotes");
		click("emote:clap");
		check("an emote can be picked", mc -> "clap".equals(Emotes.current()));
		context.takeScreenshot("wardrobe-emotes");
		click("emote-world");
		context.waitTicks(10);
		check("Play in world shows it from the front", mc -> mc.screen == null && mc.options.getCameraType() == CameraType.THIRD_PERSON_FRONT);
		context.takeScreenshot("emote-world");
		context.runOnClient(mc -> Emotes.play("stop"));
		context.waitTicks(3);
		check("the camera returns afterwards", mc -> mc.options.getCameraType() == CameraType.FIRST_PERSON);

		input.pressKey(GLFW.GLFW_KEY_B);
		context.waitTicks(10);
		check("B opens the emote wheel", mc -> mc.screen instanceof EmoteWheelScreen);
		context.takeScreenshot("emote-wheel");
		click("wheel:dab");
		check("tapping a slice plays it", mc -> mc.screen == null && "dab".equals(Emotes.current()));
		context.runOnClient(mc -> Emotes.play("stop"));
		context.waitTicks(3);

		// ---- the extra mods ----
		context.runOnClient(mc -> {
			for (String id : new String[] {"clock", "days", "speed", "memory", "server", "biome", "light", "saturation", "itemcount", "combo", "reach",
					"stopwatch", "playtime", "pack", "waypoints", "fullbright", "time", "weather", "hurtcam", "fov", "bobbing", "sneak", "hitbox",
					"chunks", "scoreboard", "bossbar", "titles", "chattime", "freelook", "snaplook"}) {
				AetherClient.module(id).enabled = true;
			}
			AetherClient.module("time").setting("time").set("midnight");
			AetherClient.module("weather").setting("weather").set("rain");
		});
		context.waitTicks(10);
		check("Fullbright raises the brightness", mc -> mc.options.gamma().get() > 1);
		check("Time Changer sets midnight", mc -> mc.level.getDayTime() % 24000 == 18000);
		check("Weather Changer makes rain", mc -> mc.level.getRainLevel(1) > 0.9f);
		check("No Hurt Cam and Toggle Sneak apply", mc -> mc.options.damageTiltStrength().get() == 0 && mc.options.toggleCrouch().get());
		input.pressKey(GLFW.GLFW_KEY_N);
		context.waitTicks(3);
		input.pressKey(GLFW.GLFW_KEY_J);
		context.waitTicks(20);
		check("the waypoint key saves a place", mc -> AetherClient.waypoints.in(Tweaks.world(mc), Tweaks.dimension(mc)).size() == 1);
		check("the stopwatch key starts it", mc -> Tweaks.watchRunning());
		world.getServer().runCommand("execute at @p run summon minecraft:husk ^ ^ ^2 {NoAI:1b}");
		context.runOnClient(mc -> mc.player.setXRot(0));
		context.waitTicks(10);
		input.pressKey(options -> options.keyAttack);
		context.waitTicks(3);
		check("hitting a mob fills reach and combo", mc -> Tweaks.reach > 0.5 && Tweaks.combo == 1);
		context.takeScreenshot("extra-mods");
		input.holdKey(GLFW.GLFW_KEY_LEFT_ALT);
		context.waitTicks(3);
		float yaw = context.computeOnClient(mc -> mc.player.getYRot());
		context.runOnClient(mc -> mc.player.turn(600, 0));
		context.waitTicks(3);
		check("Freelook turns the camera and not the player", mc -> mc.player.getYRot() == yaw && Tweaks.lookYaw != yaw);
		context.takeScreenshot("freelook");
		input.releaseKey(GLFW.GLFW_KEY_LEFT_ALT);
		context.waitTicks(3);
		check("letting go returns to first person", mc -> mc.options.getCameraType() == CameraType.FIRST_PERSON);
		context.setScreen(() -> new WaypointsScreen(null));
		context.waitTicks(3);
		click("forget:0");
		check("a waypoint can be deleted", mc -> AetherClient.waypoints.in(Tweaks.world(mc), Tweaks.dimension(mc)).isEmpty());
		context.setScreen(() -> new ModsScreen(null));
		context.waitTicks(3);
		click("tab:Utility");
		context.takeScreenshot("mods-utility");
		click("tab:All");
		context.runOnClient(mc -> mc.screen.mouseScrolled(mc.screen.width / 2.0, mc.screen.height / 2.0, 0, -100));
		context.waitTicks(3);
		context.takeScreenshot("mods-bottom");
		// Only the two line overlays, in daylight, so they can be seen.
		context.runOnClient(mc -> {
			AetherClient.MODULES.all().forEach(m -> m.enabled = false);
			AetherClient.module("time").enabled = AetherClient.module("weather").enabled = true;
			AetherClient.module("time").setting("time").set("noon");
			AetherClient.module("weather").setting("weather").set("clear");
			AetherClient.module("hitbox").enabled = AetherClient.module("chunks").enabled = true;
		});
		context.setScreen(() -> null);
		context.waitTicks(40);
		check("hitboxes and chunk borders are switched on in the game", mc -> mc.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES)
				&& mc.debugEntries.isCurrentlyEnabled(DebugScreenEntries.CHUNK_BORDERS));
		context.takeScreenshot("lines");
		// ---- the second batch ----
		context.runOnClient(mc -> {
			for (String id : new String[] {"outline", "hitcolor", "tnt", "itemphysics", "crits", "motionblur", "screenshots", "autotext", "nofire"}) {
				AetherClient.module(id).enabled = true;
			}
			AetherClient.module("hitbox").enabled = AetherClient.module("chunks").enabled = false;
		});
		world.getServer().runCommand("execute at @p run summon minecraft:tnt ^2 ^ ^4 {fuse:200}");
		world.getServer().runCommand("execute at @p run summon minecraft:item ^-1 ^ ^2 {Item:{id:\"minecraft:diamond_sword\"},PickupDelay:32767}");
		context.runOnClient(mc -> mc.player.setXRot(25));
		context.waitTicks(20);
		check("Hit Color repaints the hurt tint", mc -> (Visuals.hitPixel(mc) & 0xFFFFFF) == 0x40C8FF);
		check("the motion blur shader loads", mc -> Visuals.blurChain() != null);
		context.takeScreenshot("second-batch");
		input.pressKey(options -> options.keyAttack);
		input.pressKey(GLFW.GLFW_KEY_H);
		context.waitTicks(4);
		context.takeScreenshot("hit");
		context.runOnClient(mc -> AetherClient.module("noparticles").enabled = true);
		context.runOnClient(mc -> Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(), message -> { }));
		context.waitTicks(30);
		context.setScreen(() -> new ScreenshotsScreen(null));
		context.waitTicks(5);
		check("the screenshot manager lists pictures", mc -> ((ScreenshotsScreen) mc.screen).count() > 0);
		context.takeScreenshot("screenshot-manager");
		context.setScreen(() -> new ScreenshotsScreen(null));
		context.waitTicks(5);
		int shots = context.computeOnClient(mc -> ((ScreenshotsScreen) mc.screen).count());
		click("delete-shot");
		check("a screenshot can be deleted", mc -> ((ScreenshotsScreen) mc.screen).count() == shots - 1);
		context.setScreen(() -> null);
		context.runOnClient(mc -> {
			AetherClient.module("outline").setting("color").set((double) 0xFFFFD24AL);
			AetherClient.module("outline").setting("width").set(5.0);
			mc.player.setXRot(55);
		});
		context.waitTicks(10);
		context.takeScreenshot("block-outline");
		// ---- the third batch ----
		context.runOnClient(mc -> {
			AetherClient.MODULES.all().forEach(m -> m.enabled = false);
			for (String id : new String[] {"cooldowns", "tracker", "pvpinfo", "waila", "teamview", "shinypots", "menublur", "saturation2", "fog",
					"items2d", "nametags", "nickhider", "tooltips", "tabping", "badge"}) {
				AetherClient.module(id).enabled = true;
			}
		});
		world.getServer().runCommand("give @a ender_pearl 5");
		world.getServer().runCommand("give @a totem_of_undying 1");
		context.waitTicks(10);
		context.runOnClient(mc -> mc.player.getCooldowns().addCooldown(new ItemStack(Items.ENDER_PEARL), 400));
		context.waitTicks(5);
		check("Menu Blur sets the blur amount", mc -> mc.options.menuBackgroundBlurriness().get() == 8);
		check("Shiny Pots makes potions glint", mc -> new ItemStack(Items.POTION).hasFoil() && !new ItemStack(Items.STICK).hasFoil());
		check("Nick Hider swaps your name in drawn text", mc -> {
			StringBuilder drawn = new StringBuilder();
			StringDecomposer.iterateFormatted(mc.getUser().getName(), Style.EMPTY, (index, style, code) -> {
				drawn.appendCodePoint(code);
				return true;
			});
			return drawn.toString().equals("You");
		});
		check("the saturation shader loads", mc -> Visuals.saturationChain() != null);
		check("your tab list name carries the Aether logo", mc -> mc.gui.getTabList()
				.getNameForDisplay(mc.getConnection().getPlayerInfo(mc.player.getUUID())).getString().startsWith("\ue000"));
		context.takeScreenshot("third-batch");
		context.runOnClient(mc -> {
			for (String id : new String[] {"cooldowns", "tracker", "pvpinfo", "waila", "teamview"}) AetherClient.module(id).enabled = false;
		});
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		context.runOnClient(mc -> mc.player.setXRot(20));
		context.waitTicks(10);
		context.takeScreenshot("nametag");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		// ---- merged from Saturn ----
		check("the server passes your Aether mark back", mc -> aether.client.Badge.marked(mc.player));
		context.runOnClient(mc -> AetherClient.module("badge").enabled = false);
		context.waitTicks(15);
		check("turning the logo off removes the mark", mc -> !aether.client.Badge.marked(mc.player));
		context.runOnClient(mc -> {
			AetherClient.module("badge").enabled = true;
			aether.client.Boost.POTATO.apply();
		});
		context.waitTicks(5);
		check("FPS Boost changes the video settings", mc -> mc.options.renderDistance().get() == 3 && !mc.options.entityShadows().get());
		context.runOnClient(mc -> {
			aether.client.Boost.BALANCED.apply();
			AetherClient.MODULES.all().forEach(m -> m.enabled = false);
			AetherClient.module("fps").enabled = true;
			var theme = AetherClient.module("theme");
			theme.enabled = true;
			theme.setting("accent").set("gold");
			theme.setting("radius").set(5.0);
			theme.setting("border").set(true);
		});
		context.waitTicks(5);
		context.takeScreenshot("theme-hud");
		context.runOnClient(mc -> AetherClient.module("deathanim").enabled = true);
		world.getServer().runCommand("summon husk ^ ^ ^4 {NoAI:1b}");
		context.waitTicks(5);
		world.getServer().runCommand("kill @e[type=husk]");
		context.waitTicks(8);
		context.takeScreenshot("death-animation");
		world.getServer().runCommand("kill @a");
		context.waitTicks(10);
		check("you get to watch your own death", mc -> aether.client.Death.watching() && !mc.options.getCameraType().isFirstPerson());
		context.takeScreenshot("death-cam");
		context.waitTicks(60);
		context.runOnClient(mc -> mc.player.respawn());
		context.waitFor(mc -> mc.player != null && !mc.player.isDeadOrDying(), 400);
		context.waitTicks(10);
		org.slf4j.LoggerFactory.getLogger("aether-test").info("after respawn: camera {}, screen {}",
				context.computeOnClient(mc -> mc.options.getCameraType()), context.computeOnClient(mc -> String.valueOf(mc.screen)));
		check("the view returns after respawning", mc -> mc.options.getCameraType().isFirstPerson());
		context.runOnClient(mc -> AetherClient.MODULES.all().forEach(Module::reset));
		context.waitTicks(5);
		check("turning them off restores the options", mc -> mc.options.gamma().get() <= 1 && !mc.options.toggleCrouch().get());

		context.runOnClient(mc -> {
			Wardrobe.clear();
			for (String id : new String[] {"wings_angel", "hat_crown", "face_visor", "back_jetpack", "pet_slime", "aura_rainbow", "cape_galaxy"}) Wardrobe.equip(Wardrobe.byId(id));
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			mc.player.setXRot(5);
		});
		context.waitTicks(10);
		context.takeScreenshot("new-a-back");
		context.runOnClient(mc -> {
			Wardrobe.clear();
			for (String id : new String[] {"wings_angel", "hat_crown", "face_visor", "back_jetpack", "pet_slime", "aura_rainbow", "cape_galaxy"}) Wardrobe.equip(Wardrobe.byId(id));
			mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
			mc.player.setXRot(5);
		});
		context.waitTicks(10);
		context.takeScreenshot("new-a-front");
		context.runOnClient(mc -> {
			Wardrobe.clear();
			for (String id : new String[] {"wings_butterfly", "hat_wizard", "face_fox", "back_sword", "pet_ghost", "fx_hearts", "cape_mountain"}) Wardrobe.equip(Wardrobe.byId(id));
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			mc.player.setXRot(5);
		});
		context.waitTicks(10);
		context.takeScreenshot("new-b-back");
		context.runOnClient(mc -> {
			Wardrobe.clear();
			for (String id : new String[] {"wings_butterfly", "hat_wizard", "face_fox", "back_sword", "pet_ghost", "fx_hearts", "cape_mountain"}) Wardrobe.equip(Wardrobe.byId(id));
			mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
			mc.player.setXRot(5);
		});
		context.waitTicks(10);
		context.takeScreenshot("new-b-front");
		context.runOnClient(mc -> {
			Wardrobe.clear();
			for (String id : new String[] {"wings_mecha", "hat_headphones", "back_pack", "pet_drone", "aura_orbs", "cape_flame"}) Wardrobe.equip(Wardrobe.byId(id));
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			mc.player.setXRot(5);
		});
		context.waitTicks(10);
		context.takeScreenshot("new-c-back");
		context.runOnClient(mc -> {
			Wardrobe.clear();
			for (String id : new String[] {"wings_mecha", "hat_headphones", "back_pack", "pet_drone", "aura_orbs", "cape_flame"}) Wardrobe.equip(Wardrobe.byId(id));
			mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
			mc.player.setXRot(5);
		});
		context.waitTicks(10);
		context.takeScreenshot("new-c-front");
		context.runOnClient(mc -> {
			Wardrobe.clear();
			for (String id : new String[] {"sat_wings_dragon", "sat_hat_witch", "sat_pet_saturn", "sat_cape_saturn", "sat_aura_runes"}) Wardrobe.equip(Wardrobe.byId(id));
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		});
		context.waitTicks(10);
		context.takeScreenshot("sat-a");
		context.runOnClient(mc -> {
			Wardrobe.clear();
			for (String id : new String[] {"sat_wings_aurora", "sat_halo_saturn", "sat_back_swords", "sat_face_kitsune", "sat_cape_lava", "sat_pet_dragon"}) Wardrobe.equip(Wardrobe.byId(id));
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		});
		context.waitTicks(10);
		context.takeScreenshot("sat-b");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		context.setScreen(() -> new WardrobeScreen(null));
		context.waitTicks(5);
		click("cat:Wings");
		click("unequip-all");
		check("Unequip all clears the outfit", mc -> Wardrobe.outfit().isEmpty());
	}

	private static void writeSampleMod(Path jar) {
		try {
			Files.createDirectories(jar.getParent());
			try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(jar))) {
				zip.putNextEntry(new ZipEntry("fabric.mod.json"));
				zip.write("{\"id\":\"sample\",\"name\":\"Sample Mod\",\"version\":\"1.0\"}".getBytes(StandardCharsets.UTF_8));
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static boolean on(String id) {
		return AetherClient.module(id).enabled;
	}

	private static AetherScreen screen(Minecraft mc) {
		return (AetherScreen) mc.screen;
	}

	private void cursor(double x, double y) {
		double scale = context.computeOnClient(mc -> (double) mc.getWindow().getGuiScale());
		context.getInput().setCursorPos(x * scale, y * scale);
		context.waitTicks(2);
	}

	private void click(String id) {
		context.waitTicks(3);
		double[] point = context.computeOnClient(mc -> {
			double[] p = screen(mc).centre(id);
			if (p == null) throw new AssertionError("Not on screen: " + id);
			return p;
		});
		cursor(point[0], point[1]);
		context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		context.waitTicks(5);
	}

	private void check(String what, Predicate<Minecraft> test) {
		if (!context.computeOnClient(mc -> test.test(mc))) throw new AssertionError("Failed: " + what);
		System.out.println("AETHER CHECK PASSED: " + what);
	}
}
