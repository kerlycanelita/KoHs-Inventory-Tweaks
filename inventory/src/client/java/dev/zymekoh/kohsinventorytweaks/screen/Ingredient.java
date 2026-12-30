package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.config.HerziumConfig.Feature;
import dev.zymekoh.kohsinventorytweaks.compat.VanillaFixes;
import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig;
import dev.zymekoh.kohsinventorytweaks.ui.ZIcon;
import dev.zymekoh.kohsinventorytweaks.ui.ZItems;
import dev.zymekoh.kohsinventorytweaks.ui.ZMotion;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Each thing that stops the hotbar or the inventory from waiting, as an item: the same one is on the crafting table and
 * beside its option. The order is that of the grid: a row for the hotbar, one for the inventory and one for both.
 */
enum Ingredient implements ZIcon {
	PREVIEW(Feature.PREVIEW, Items.SUGAR),
	SWAP(Feature.SWAP_PREVIEW, Items.SHIELD),
	HAND(Feature.NO_EQUIP_DIP, Items.GOLDEN_APPLE),
	OPENING("super_fast_inventory", c -> c.superFastInventory, (c, on) -> c.superFastInventory = on, Items.FEATHER),
	POINTER("shortcuts_follow_pointer", c -> c.shortcutsFollowPointer, (c, on) -> c.shortcutsFollowPointer = on, Items.TARGET),
	STEADY("steady_inventory", c -> c.steadyInventory, (c, on) -> c.steadyInventory = on, Items.TOTEM_OF_UNDYING),
	FIRST_HIT(Feature.FIRST_HIT, Items.MACE),
	INDICATOR(Feature.SMOOTH_INDICATOR, Items.CLOCK),
	LEAVE("leave_with_movement", c -> c.leaveWithMovementKeys, (c, on) -> c.leaveWithMovementKeys = on, Items.LEATHER_BOOTS);

	/** The option's text, which is also how its row is found. */
	final String key;
	final Predicate<InventoryTweaksConfig> get;
	final BiConsumer<InventoryTweaksConfig, Boolean> set;
	private final Item item;

	Ingredient(final Feature feature, final Item item) {
		this.key = feature.key();
		this.get = config -> config.herzium.on(feature);
		this.set = (config, on) -> config.herzium = config.herzium.with(feature, on);
		this.item = item;
	}

	Ingredient(final String option, final Predicate<InventoryTweaksConfig> get, final BiConsumer<InventoryTweaksConfig, Boolean> set, final Item item) {
		this.key = "screen.kohs_inventory_tweaks." + option;
		this.get = get;
		this.set = set;
		this.item = item;
	}

	/** The ones this version of Minecraft needs: where the game already does the same, there is nothing to put on the table. */
	static List<Ingredient> present() {
		return Arrays.stream(values()).filter(each -> each != POINTER || !VanillaFixes.SHORTCUTS_FOLLOW_THE_POINTER).toList();
	}

	/** Shortcuts are part of the fast inventory: without it they are the game's. */
	boolean works(final InventoryTweaksConfig config) {
		return this.get.test(config) && (this != POINTER || config.superFastInventory);
	}

	void drawItem(final GuiGraphicsExtractor graphics, final int x, final int y) {
		ZItems.draw(graphics, this.item, false, x, y);
	}

	@Override
	public void draw(final GuiGraphicsExtractor graphics, final int x, final int y, final int size, final float energy) {
		float e = ZMotion.clamp01(energy);
		float t = ZMotion.seconds();
		float scale = size / 16.0F * (0.84F + 0.1F * e);
		float hop = (float) -Math.abs(Math.sin(t * (1.6F + 5.0F * e) + this.ordinal() * 0.7F)) * size / 16.0F * (0.3F + 1.7F * e);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + size * 0.5F, y + size * 0.5F + hop);
		graphics.pose().scale(scale, scale);
		graphics.pose().translate(-8.0F, -8.0F);
		this.drawItem(graphics, 0, 0);
		graphics.pose().popMatrix();
	}
}
