package aether.test;

import aether.client.AetherClient;
import aether.client.gui.AetherScreen;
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
import net.minecraft.client.gui.screens.TitleScreen;
import org.lwjgl.glfw.GLFW;

import java.util.function.Predicate;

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
		click("back");
		context.runOnClient(mc -> AetherClient.customTitle = false);
		context.setScreen(TitleScreen::new);
		context.waitTicks(5);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			var input = context.getInput();
			context.waitTicks(10);
			context.takeScreenshot("hud-defaults");

			input.pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
			context.waitTicks(10);
			check("Right Shift opens the Mods Menu", mc -> mc.screen instanceof ModsScreen);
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

			context.setScreen(() -> new KeybindsScreen(null));
			context.waitTicks(5);
			click("key:1");
			input.pressKey(GLFW.GLFW_KEY_V);
			context.waitTicks(3);
			check("zoom can be rebound", mc -> AetherClient.zoomKey.saveString().equals("key.keyboard.v"));
			context.takeScreenshot("keybinds");
			click("defaults");
			check("keys reset", mc -> AetherClient.zoomKey.isDefault());

			context.setScreen(() -> new ModFilesScreen(null));
			context.waitTicks(5);
			context.takeScreenshot("mod-files");
			context.setScreen(() -> null);
			context.waitTicks(5);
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
