package aether.client;

import aether.client.cosmetics.CosmeticLayer;
import aether.client.cosmetics.Outfits;
import aether.client.gui.ModsScreen;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.CameraType;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import aether.client.gui.TitleMenuScreen;
import aether.core.ClickCounter;
import aether.core.Module;
import aether.core.Modules;
import aether.core.ProfileStore;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class AetherClient implements ClientModInitializer {
	public static final Modules MODULES = new Modules();
	public static final ClickCounter LEFT = new ClickCounter(), RIGHT = new ClickCounter();
	/** The profile that is loaded at startup and saved whenever a menu closes. */
	public static final String CURRENT = "current";
	private static final Logger LOG = LoggerFactory.getLogger("aether");

	public static ProfileStore profiles;
	public static aether.core.Accounts accounts;
	public static KeyMapping menuKey, zoomKey, emoteKey, lookKey, snapKey, watchKey, waypointKey, textKey;
	public static aether.core.Waypoints waypoints;
	/** Turned off by the automated test, which needs the vanilla title screen. */
	public static boolean customTitle = true;

	private static boolean zoomToggled, sprintForced, sprintBefore;
	private static float zoomNow = 1;
	private static CameraType cameraBefore;
	private static double zoomScroll = 1;
	private static long lastFrame;

	@Override
	public void onInitializeClient() {
		try {
			profiles = new ProfileStore(FabricLoader.getInstance().getConfigDir().resolve("aether"));
		} catch (IOException e) {
			throw new IllegalStateException("Cannot create the Aether config folder", e);
		}
		profiles.load(CURRENT, MODULES);
		// The profile list only reads *.json names that are valid profiles, so this one has a dot in it.
		Outfits.load(FabricLoader.getInstance().getConfigDir().resolve("aether/wardrobe.v1.json"));
		accounts = new aether.core.Accounts(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("aether/accounts.v1.txt"));
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new CosmeticLayer(avatar));
		});

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("aether", "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.aether.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.aether.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

		emoteKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.aether.emotes", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));

		lookKey = key(category, "freelook", GLFW.GLFW_KEY_LEFT_ALT);
		snapKey = key(category, "snaplook", GLFW.GLFW_KEY_G);
		watchKey = key(category, "stopwatch", GLFW.GLFW_KEY_J);
		waypointKey = key(category, "waypoint", GLFW.GLFW_KEY_N);
		textKey = key(category, "autotext", GLFW.GLFW_KEY_H);
		waypoints = new aether.core.Waypoints(FabricLoader.getInstance().getConfigDir().resolve("aether/waypoints.v1.txt"));
		Tweaks.init();
		hideable(VanillaHudElements.SCOREBOARD, "scoreboard");
		hideable(VanillaHudElements.BOSS_BAR, "bossbar");
		hideable(VanillaHudElements.TITLE_AND_SUBTITLE, "titles");

		HudElementRegistry.attachElementBefore(VanillaHudElements.PLAYER_LIST, Identifier.fromNamespaceAndPath("aether", "hud"), (g, delta) -> Hud.render(g));
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (g, delta) -> {
			Minecraft mc = Minecraft.getInstance();
			if (module("crosshair").enabled && mc.options.getCameraType().isFirstPerson() && !mc.debugEntries.isOverlayVisible()) Hud.crosshair(g);
			else vanilla.render(g, delta);
		});
		// The potion module replaces the vanilla effect icons.
		HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, vanilla -> (g, delta) -> {
			if (!module("potions").enabled) vanilla.render(g, delta);
		});

		// Touch players have no Right Shift, so the menu is also a button.
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			// Buttons cannot be pressed while you are watching your own death.
			if (screen instanceof net.minecraft.client.gui.screens.DeathScreen) {
				net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseClick(screen).register((s, click) -> !Death.watching());
			}
			if (screen instanceof PauseScreen || screen instanceof TitleScreen) {
				Screens.getButtons(screen).add(Button.builder(Component.literal("Aether"), b -> client.setScreen(new ModsScreen(screen)))
						.bounds(width - 64, 4, 60, 20).build());
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(AetherClient::tick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
			Tweaks.restore(mc);
			save();
		});
	}

	private static KeyMapping key(KeyMapping.Category category, String id, int code) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.aether." + id, InputConstants.Type.KEYSYM, code, category));
	}

	private static void hideable(Identifier element, String mod) {
		HudElementRegistry.replaceElement(element, vanilla -> (g, delta) -> {
			if (!module(mod).enabled) vanilla.render(g, delta);
		});
	}

	/** Plays an emote seen from the front, then puts the camera back. */
	public static void emote(String name) {
		Minecraft mc = Minecraft.getInstance();
		if (cameraBefore == null) cameraBefore = mc.options.getCameraType();
		mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
		Emotes.play(name);
	}

	public static Module module(String id) {
		return MODULES.get(id);
	}

	public static void save() {
		try {
			profiles.save(CURRENT, MODULES);
		} catch (IOException e) {
			LOG.error("Could not save settings", e);
		}
	}

	public static void pressed(InputConstants.Key key) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options == null || mc.screen != null) return;
		long now = System.currentTimeMillis();
		if (KeyBindingHelper.getBoundKeyOf(mc.options.keyAttack).equals(key)) LEFT.click(now);
		if (KeyBindingHelper.getBoundKeyOf(mc.options.keyUse).equals(key)) RIGHT.click(now);
	}

	public static boolean ready() {
		return MODULES != null && accounts != null;
	}

	private static void tick(Minecraft mc) {
		if (customTitle && module("theme").setting("mainmenu").on() && mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new TitleMenuScreen());
		if (cameraBefore != null && Emotes.current() == null) {
			mc.options.setCameraType(cameraBefore);
			cameraBefore = null;
		}
		while (menuKey.consumeClick()) {
			if (mc.screen == null) mc.setScreen(new aether.client.gui.HudEditorScreen(null));
		}
		while (emoteKey.consumeClick()) {
			if (mc.screen == null) mc.setScreen(new aether.client.gui.EmoteWheelScreen());
		}
		Tweaks.tick(mc);
		Module zoom = module("zoom");
		boolean toggle = zoom.setting("mode").choice().equals("toggle");
		while (zoomKey.consumeClick()) {
			if (toggle) zoomToggled = !zoomToggled;
		}
		if (!toggle || !zoom.enabled || mc.player == null) zoomToggled = false;
		if (!isZooming()) zoomScroll = 1;

		// Toggle Sprint borrows the vanilla option and gives it back when switched off.
		boolean sprint = module("sprint").enabled;
		if (sprint) {
			if (!sprintForced) {
				sprintBefore = mc.options.toggleSprint().get();
				sprintForced = true;
			}
			mc.options.toggleSprint().set(true);
		} else if (sprintForced) {
			mc.options.toggleSprint().set(sprintBefore);
			sprintForced = false;
		}
	}

	public static boolean isZooming() {
		return module("zoom").enabled && Minecraft.getInstance().screen == null && (zoomKey.isDown() || zoomToggled);
	}

	/** Called once per frame by the camera; eases toward the wanted magnification. */
	public static float zoomDivisor() {
		Module zoom = module("zoom");
		float wanted = isZooming() ? (float) Math.clamp(zoom.setting("factor").number() * zoomScroll, 1.5, 30) : 1;
		long now = System.nanoTime();
		float seconds = Math.min(0.1f, (now - lastFrame) / 1.0e9f);
		lastFrame = now;
		if (zoom.setting("smooth").on()) zoomNow += (wanted - zoomNow) * Math.min(1, seconds * 14);
		else zoomNow = wanted;
		return Math.max(1, zoomNow);
	}

	/** True when the scroll was used for zooming and must not switch hotbar slots. */
	public static boolean scrollZoom(double amount) {
		// The wheel also moves long item descriptions.
		if (module("tooltips").enabled && Minecraft.getInstance().screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) {
			Tweaks.tooltipScroll += (float) amount * 10;
		}
		if (amount == 0 || !isZooming()) return false;
		zoomScroll = Math.clamp(zoomScroll * (amount > 0 ? 1.2 : 1 / 1.2), 0.2, 5);
		return true;
	}
}
