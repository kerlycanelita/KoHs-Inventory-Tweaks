package dev.zymekoh.kohsinventorytweaks.ui;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Items as pictures of the interface. In a world they are the real thing; on the title screen an item has no
 * components yet and making a stack of one closes the game, so there it is its flat picture from the resources.
 */
public final class ZItems {
	private static final String SHIELD = "entity/shield/shield_base_nopattern";
	private static final Map<Item, ItemStack> PLAIN = new IdentityHashMap<>();
	private static final Map<Item, ItemStack> SHINY = new IdentityHashMap<>();
	private static final Map<Item, Identifier> PICTURES = new IdentityHashMap<>();
	private static final List<String> PLACES = List.of(
		"item/%s", "item/%s_00", "block/%s", "block/%s_front", "block/%s_side", "block/%s_top", "item/%s_minecart"
	);
	private static final Identifier NOTHING = Identifier.withDefaultNamespace("textures/item/barrier.png");
	/** The ones the game makes with a model or dyes as it draws them: they have no flat picture that looks like them. */
	private static final Map<Item, Piece[]> MADE = Map.of(
		// Its planks between its two rims; the twenty-two rows of the texture do not fit in an item's sixteen.
		Items.SHIELD, new Piece[] {new Piece(SHIELD, 1, 1, 2, 0, 12, 13), new Piece(SHIELD, 1, 20, 2, 13, 12, 3)},
		Items.CHEST, chest("normal"),
		Items.ENDER_CHEST, chest("ender"),
		Items.ZOMBIE_HEAD, new Piece[] {new Piece(Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png"), 8, 8, 0, 0, 16, 8, 2, 64, -1)},
		Items.LEATHER_BOOTS, new Piece[] {worn("leather_boots", 0xFFA06540), worn("leather_boots_overlay", -1)}
	);

	private ZItems() {
	}

	/** Whether items can be drawn as such. */
	public static boolean real() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.level != null && minecraft.player != null;
	}

	/** The item at 16 pixels, wherever the pose has it. */
	public static void draw(final GuiGraphicsExtractor graphics, final Item item, final boolean shiny, final int x, final int y) {
		if (real()) {
			graphics.item((shiny ? SHINY : PLAIN).computeIfAbsent(item, shiny ? ZItems::shining : ItemStack::new), x, y);
			return;
		}
		Piece[] pieces = MADE.get(item);
		if (pieces == null) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, PICTURES.computeIfAbsent(item, ZItems::picture), x, y, 0.0F, 0.0F, 16, 16, 16, 16);
			return;
		}
		for (Piece piece : pieces) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, piece.texture, x + piece.x, y + piece.y, piece.u, piece.v, piece.width, Math.abs(piece.rows) * piece.size,
				piece.width / piece.size, piece.rows, piece.sheet, piece.sheet, piece.color);
		}
	}

	/**
	 * A part of a texture of the game, put where it goes in the sixteen pixels of an item; {@code size} is how large each of
	 * its pixels is. Fewer rows than none: the texture has it upside down, as a chest's.
	 */
	private record Piece(Identifier texture, float u, float v, int x, int y, int width, int rows, int size, int sheet, int color) {
		Piece(final String texture, final float u, final float v, final int x, final int y, final int width, final int rows) {
			this(Identifier.withDefaultNamespace("textures/" + texture + ".png"), u, v, x, y, width, rows, 1, 64, -1);
		}
	}

	private static Piece[] chest(final String name) {
		String texture = "entity/chest/" + name;
		return new Piece[] {new Piece(texture, 42, 43, 1, 5, 14, -10), new Piece(texture, 42, 19, 1, 1, 14, -5), new Piece(texture, 1, 5, 7, 4, 2, -4)};
	}

	private static Piece worn(final String texture, final int color) {
		return new Piece(Identifier.withDefaultNamespace("textures/item/" + texture + ".png"), 0, 0, 0, 0, 16, 16, 1, 16, color);
	}

	private static ItemStack shining(final Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		return stack;
	}

	private static Identifier picture(final Item item) {
		String name = BuiltInRegistries.ITEM.getKey(item).getPath();
		for (String place : PLACES) {
			Identifier picture = Identifier.withDefaultNamespace("textures/" + place.formatted(name) + ".png");
			if (Minecraft.getInstance().getResourceManager().getResource(picture).isPresent()) {
				return picture;
			}
		}
		return NOTHING;
	}
}
