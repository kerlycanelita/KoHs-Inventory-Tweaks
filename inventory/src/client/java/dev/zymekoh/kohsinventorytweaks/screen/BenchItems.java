package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.kohsinventorytweaks.config.InventoryTweaksConfig.ItemHighlight;
import dev.zymekoh.kohsinventorytweaks.render.ItemHighlighterController;
import dev.zymekoh.kohsinventorytweaks.ui.ZDraw;
import dev.zymekoh.kohsinventorytweaks.ui.ZTheme;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** The items that stand out, in slots of their own: touch one to change how it does. */
final class BenchItems extends BenchRow {
	private static final int SLOT = 20;
	private final BenchScreen screen;
	private final Map<String, ItemStack> stacks = new HashMap<>();

	BenchItems(final BenchScreen screen, final String key) {
		super(screen, key, 0);
		this.screen = screen;
	}

	private List<ItemHighlight> items() {
		return this.bench.config().itemHighlights;
	}

	private ItemStack stack(final String id) {
		return this.stacks.computeIfAbsent(id, key -> {
			Identifier name = Identifier.tryParse(key);
			return name == null ? ItemStack.EMPTY : BuiltInRegistries.ITEM.getOptional(name).map(ItemStack::new).orElse(ItemStack.EMPTY);
		});
	}

	private static int columns(final int width) {
		return Math.max(1, width / SLOT);
	}

	@Override
	int height(final Font font, final int width) {
		int rows = Math.max(1, (this.items().size() + columns(width) - 1) / columns(width));
		return LINE - 1 + rows * SLOT + 3;
	}

	@Override
	void draw(final GuiGraphicsExtractor graphics, final Font font, final int x, final int y, final int width, final int mouseX, final int mouseY) {
		this.label(graphics, font, x, y + 6, width);
		List<ItemHighlight> items = this.items();
		if (items.isEmpty()) {
			for (int column = 0; column < columns(width); column++) {
				graphics.outline(x + column * SLOT, y + LINE - 1, SLOT - 2, SLOT - 2, ZTheme.BORDER_SOFT);
			}
			return;
		}
		ItemHighlight picked = this.screen.picked(this.bench.config());
		for (int index = 0; index < items.size(); index++) {
			ItemHighlight item = items.get(index);
			int left = index % columns(width) * SLOT;
			int top = LINE - 1 + index / columns(width) * SLOT;
			ItemHighlighterController.drawHighlightLayer(graphics, x + left, y + top, 18, item, false);
			graphics.item(this.stack(item.itemId), x + left + 1, y + top + 1);
			ItemHighlighterController.drawHighlightLayer(graphics, x + left, y + top, 18, item, true);
			if (picked != null && picked.itemId.equals(item.itemId)) {
				ZDraw.brackets(graphics, x + left - 1, y + top - 1, 20, 20, 6, ZTheme.TEXT);
			} else if (inside(mouseX, mouseY, left, top, SLOT, SLOT)) {
				ZDraw.brackets(graphics, x + left - 1, y + top - 1, 20, 20, 6, ZTheme.LILAC);
			}
		}
	}

	@Override
	boolean press(final double x, final double y, final int width) {
		int index = (int) ((y - LINE + 1) / SLOT) * columns(width) + (int) (x / SLOT);
		if (!this.usable() || y < LINE - 1 || index < 0 || index >= this.items().size() || x >= columns(width) * SLOT) {
			return false;
		}
		this.screen.pickItem(this.items().get(index).itemId);
		return true;
	}

	@Override
	Component state() {
		return Component.literal(Integer.toString(this.items().size()));
	}
}
