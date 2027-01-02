package aether.client.gui;

import aether.client.AetherClient;
import aether.client.Emotes;
import aether.client.Ui;
import aether.client.cosmetics.CapeArt;
import aether.client.cosmetics.Cosmetic;
import aether.client.cosmetics.CosmeticLayer;
import aether.client.cosmetics.Outfits;
import aether.client.cosmetics.Thumbnails;
import aether.client.cosmetics.Wardrobe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;

/** The cosmetics locker: browse, try on, recolour and equip, with a live 3D preview. */
public final class WardrobeScreen extends AetherScreen {
	private static final String[] TABS = {"Cloaks", "Wings", "Hats", "Bandanas", "Masks", "Bodywear", "Pets", "Auras", "Emotes"};
	private static final int SIDE = 66, PREVIEW_W = 104, CARD_W = 69, CARD_H = 62;
	private static int tab;
	private Cosmetic selected;
	/** What the preview wears: the equipped items plus anything being tried on. */
	private Map<Cosmetic.Slot, Cosmetic> trying = Wardrobe.outfit();
	private float spin = 205, spinSpeed;
	private float zoom = 1, zoomShown = 1;
	private boolean spinning;

	public WardrobeScreen(Screen parent) {
		super("Cosmetics", parent);
		select(tab);
	}

	private int previewX() {
		return left + panelW - PREVIEW_W - 6;
	}

	private int previewY() {
		return top + 26;
	}

	private int previewH() {
		return panelH - 48;
	}

	private int gridX() {
		return left + SIDE + 10;
	}

	private int gridW() {
		return panelW - SIDE - PREVIEW_W - 22;
	}

	private int gridBottom() {
		return top + panelH - 54;
	}

	private boolean emotes() {
		return TABS[tab].equals("Emotes");
	}

	private List<Cosmetic> items() {
		return Wardrobe.ALL.stream().filter(c -> switch (TABS[tab]) {
			case "Cloaks" -> c.slot == Cosmetic.Slot.CAPE;
			case "Wings" -> c.slot == Cosmetic.Slot.WINGS;
			case "Hats" -> c.slot == Cosmetic.Slot.HAT || c.slot == Cosmetic.Slot.HALO;
			case "Bandanas" -> c.slot == Cosmetic.Slot.BANDANA;
			case "Masks" -> c.slot == Cosmetic.Slot.FACE;
			case "Bodywear" -> c.slot == Cosmetic.Slot.BACK;
			case "Pets" -> c.slot == Cosmetic.Slot.PET;
			case "Auras" -> c.slot == Cosmetic.Slot.AURA || c.slot == Cosmetic.Slot.PARTICLES;
			default -> false;
		}).toList();
	}

	private void select(int newTab) {
		tab = newTab;
		scroll = 0;
		selected = items().stream().filter(Wardrobe::isEquipped).findFirst().orElse(items().isEmpty() ? null : items().get(0));
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		button(g, "unequip-all", "Unequip all", left + panelW - 100, top + 5, 72, CARD, mouseX, mouseY, () -> {
			Wardrobe.clear();
			trying.clear();
			Outfits.save();
		});
		for (int i = 0; i < TABS.length; i++) {
			int index = i;
			button(g, "cat:" + TABS[i], TABS[i], left + 6, top + 26 + i * 19, SIDE, tab == i ? aether.client.Theme.accent() : CARD, mouseX, mouseY, () -> select(index));
		}
		preview(g, mouseX, mouseY);
		if (emotes()) emoteList(g, mouseX, mouseY);
		else {
			grid(g, mouseX, mouseY);
			details(g, mouseX, mouseY);
		}
	}

	private void preview(GuiGraphics g, int mouseX, int mouseY) {
		int x = previewX(), y = previewY(), h = previewH();
		Ui.round(g, x, y, PREVIEW_W, h, 9, 0xFF3A3A40);
		Ui.round(g, x + 1, y + 1, PREVIEW_W - 2, h - 2, 8, 0xFF101012);
		zoomShown += (zoom - zoomShown) * 0.25f;
		if (!spinning) {
			spin += spinSpeed;
			spinSpeed *= 0.92f;
		}
		LocalPlayer player = minecraft.player;
		if (player == null) {
			Ui.center(g, "Join a world to", x + PREVIEW_W / 2, y + h / 2 - 10, Ui.MUTED);
			Ui.center(g, "see yourself in 3D", x + PREVIEW_W / 2, y + h / 2 + 2, Ui.MUTED);
		} else {
			entity(g, player);
		}
		int by = y + h + 3;
		button(g, "zoom-out", "-", x, by, 24, CARD, mouseX, mouseY, () -> zoom = Math.max(0.6f, zoom - 0.25f));
		button(g, "zoom-in", "+", x + 26, by, 24, CARD, mouseX, mouseY, () -> zoom = Math.min(2.5f, zoom + 0.25f));
		button(g, "turn", "Turn", x + 52, by, 52, CARD, mouseX, mouseY, () -> spinSpeed = 14.4f);
	}

	private void entity(GuiGraphics g, LocalPlayer player) {
		@SuppressWarnings("unchecked")
		EntityRenderer<LocalPlayer, ?> renderer = (EntityRenderer<LocalPlayer, ?>) (Object) minecraft.getEntityRenderDispatcher().getRenderer(player);
		EntityRenderState raw = renderer.createRenderState(player, 1.0f);
		if (!(raw instanceof AvatarRenderState state)) return;
		state.lightCoords = 0x00F000F0;
		state.shadowPieces.clear();
		state.outlineColor = 0;
		state.nameTag = null;
		state.bodyRot = 180 + spin;
		state.yRot = 0;
		state.xRot = 0;
		state.walkAnimationSpeed = 0;
		state.isCrouching = false;
		state.boundingBoxHeight /= state.scale;
		state.boundingBoxWidth /= state.scale;
		state.scale = 1;
		state.setData(CosmeticLayer.OUTFIT, trying);
		Cosmetic cape = trying.get(Cosmetic.Slot.CAPE);
		state.showCape = cape != null;
		PlayerSkin skin = state.skin;
		if (cape != null) {
			var id = CapeArt.texture(cape, Wardrobe.capeColor(cape), Wardrobe.time());
			ClientAsset.ResourceTexture texture = new ClientAsset.ResourceTexture(id, id);
			state.skin = new PlayerSkin(skin.body(), texture, texture, skin.model(), skin.secure());
			state.chestEquipment = ItemStack.EMPTY;
		}
		Quaternionf tilt = new Quaternionf().rotateX(0.12f);
		Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
		int x0 = previewX() + 2, y0 = previewY() + 2, x1 = previewX() + PREVIEW_W - 2, y1 = previewY() + previewH() - 2;
		float size = (y1 - y0) * 0.33f * zoomShown;
		Vector3f offset = new Vector3f(0, state.boundingBoxHeight / 2 + 0.12f, 0);
		g.submitEntityRenderState(state, size, offset, rotation, tilt, x0, y0, x1, y1);
	}

	private void grid(GuiGraphics g, int mouseX, int mouseY) {
		List<Cosmetic> items = items();
		int gx = gridX(), gy = previewY(), bottom = gridBottom();
		int columns = Math.max(1, (gridW() + 4) / (CARD_W + 4));
		int pixels = Math.max(16, Math.min(160, (int) (36 * minecraft.getWindow().getGuiScale())));
		maxScroll = Math.max(0, (items.size() + columns - 1) / columns * (CARD_H + 4) - 4 - (bottom - gy));
		clip(g, gy, bottom);
		for (int i = 0; i < items.size(); i++) {
			Cosmetic c = items.get(i);
			int x = gx + (i % columns) * (CARD_W + 4), y = gy + (i / columns) * (CARD_H + 4) - (int) scroll;
			if (y > bottom || y + CARD_H < gy) continue;
			float lit = Ui.toward("item" + c.id, c == selected ? 1 : over(mouseX, mouseY, x, y, CARD_W, CARD_H) ? 0.5f : 0);
			Ui.round(g, x, y, CARD_W, CARD_H, 8, Ui.mix(Ui.alpha(c.rarity.color, 0x55), c.rarity.color, lit));
			Ui.round(g, x + 1, y + 1, CARD_W - 2, CARD_H - 2, 7, Ui.mix(Ui.CARD, Ui.CARD_HOVER, lit));
			var id = Thumbnails.of(c, pixels);
			g.blit(RenderPipelines.GUI_TEXTURED, id, x + (CARD_W - 36) / 2, y + 6, 0f, 0f, 36, 36, pixels, pixels, pixels, pixels);
			Ui.center(g, Ui.trim(c.name, CARD_W - 6), x + CARD_W / 2, y + 46, Ui.WHITE);
			Ui.round(g, x + 12, y + CARD_H - 4, CARD_W - 24, 1.5f, 0.75f, c.rarity.color);
			if (Wardrobe.isEquipped(c)) {
				Ui.dot(g, x + CARD_W - 7, y + 7, 4, ON);
				Ui.dot(g, x + CARD_W - 7, y + 7, 1.6f, Ui.WHITE);
			}
			zone("item:" + c.id, x, y, CARD_W, CARD_H, () -> {
				selected = c;
				trying.put(c.slot, c);
			});
		}
		unclip(g);
	}

	private void details(GuiGraphics g, int mouseX, int mouseY) {
		Cosmetic c = selected;
		int x = gridX(), y = gridBottom() + 4, w = gridW();
		Ui.round(g, x, y, w, 46, 9, 0x70000000);
		Ui.text(g, c.name, x + 8, y + 5, Ui.WHITE, false);
		Ui.text(g, c.rarity.label, x + 8, y + 15, c.rarity.color, false);
		boolean equipped = Wardrobe.isEquipped(c);
		button(g, "equip", equipped ? "Unequip" : "Equip", x + 6, y + 27, 62, equipped ? OFF : ON, mouseX, mouseY, () -> {
			if (equipped) {
				Wardrobe.unequip(c.slot);
				trying.remove(c.slot);
			} else {
				Wardrobe.equip(c);
				trying.put(c.slot, c);
			}
			Outfits.save();
		});
		int tint = Wardrobe.tintIndex(c);
		button(g, "colour", "Colour: " + Wardrobe.COLOR_NAMES[tint], x + 72, y + 27, Math.min(110, w - 78), CARD, mouseX, mouseY, () -> {
			Wardrobe.setTint(c.id, tint + 1);
			Outfits.save();
		});
	}

	private void emoteList(GuiGraphics g, int mouseX, int mouseY) {
		int x = gridX(), y = previewY(), w = Math.min(160, gridW());
		for (String name : Emotes.NAMES) {
			String label = Character.toUpperCase(name.charAt(0)) + name.substring(1);
			button(g, "emote:" + name, label, x, y, w, name.equals(Emotes.current()) ? aether.client.Theme.accent() : CARD, mouseX, mouseY, () -> {
				// The preview shows it here; "Play in world" shows it on you.
				Emotes.play(name);
				status = "";
			});
			y += 20;
		}
		button(g, "emote-world", "Play in world", x, y + 6, w, ON, mouseX, mouseY, () -> {
			String name = Emotes.current();
			if (minecraft.player == null) status = "Join a world first";
			else if (name == null) status = "Pick an emote first";
			else {
				AetherClient.emote(name);
				minecraft.setScreen(null);
			}
		});
	}

	private boolean onPreview(double x, double y) {
		return over(x, y, previewX(), previewY(), PREVIEW_W, previewH());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (onPreview(event.x(), event.y())) {
			spinning = true;
			spinSpeed = 0;
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (spinning) {
			spinSpeed = (float) dx * 1.6f;
			spin += (float) dx * 1.6f;
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		spinning = false;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (onPreview(x, y)) {
			zoom = (float) Math.max(0.6, Math.min(2.5, zoom + scrollY * 0.15));
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	/** For the game test. */
	public float spin() {
		return spin;
	}
}
