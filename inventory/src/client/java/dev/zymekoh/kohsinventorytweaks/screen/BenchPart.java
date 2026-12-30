package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.compat.CompanionMod;
import dev.zymekoh.herzium.gui.ModIconLoader;
import dev.zymekoh.kohsinventorytweaks.compat.CompatibilityFeature;
import dev.zymekoh.kohsinventorytweaks.compat.CompatibilityIssueManager;
import dev.zymekoh.kohsinventorytweaks.ui.ZIcon;
import dev.zymekoh.kohsinventorytweaks.ui.ZItems;
import dev.zymekoh.kohsinventorytweaks.ui.ZScene;
import java.util.Locale;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Everything there is to set, in three groups: the game itself, your inventory and the rest. Each part of the inventory
 * has its own place to touch on it.
 */
enum BenchPart {
	/** How the hotbar and the inventory stop waiting. */
	SPEED(Group.GAME, ZScene.LIGHT, null),
	/** Which key wins and how the hotbar looks. */
	HOTBAR(Group.GAME, ZScene.HOTBAR, null),
	/** Crystal Tweaks, for who has it too: a mod of its own, with a window of its own. */
	CRYSTALS(Group.GAME, CompanionMod.CRYSTALS),
	/** Where the pointer lands. */
	POINTER(Group.INVENTORY, ZScene.CURSOR, CompatibilityFeature.CURSOR_LANDING),
	/** How large it is. */
	SIZE(Group.INVENTORY, ZScene.SCALER, CompatibilityFeature.GUI_SCALER),
	/** Where the slots are. */
	SHAPE(Group.INVENTORY, ZScene.NEXT_GEN, CompatibilityFeature.INVENTORY_TWEAKS),
	/** The panel and its slots. */
	COLOURS(Group.INVENTORY, ZScene.CUSTOMIZATION, CompatibilityFeature.CUSTOMIZATION),
	/** The picture on it and the world behind it. */
	BACKDROP(Group.INVENTORY, ZScene.PICTURE, CompatibilityFeature.CUSTOMIZATION),
	/** Items that stand out. */
	ITEMS(Group.INVENTORY, ZScene.HIGHLIGHTER, CompatibilityFeature.ITEM_HIGHLIGHTER),
	/** Other players while it is open. */
	PLAYERS(Group.INVENTORY, ZScene.VISIBILITY, null),
	/** Tabs, tooltips and buttons around it. */
	AROUND(Group.INVENTORY, ZScene.AROUND, CompatibilityFeature.CUSTOMIZATION),
	/** The rest: the cat, the key, copies of the settings. */
	MORE(Group.REST, ZScene.SAFETY, null),
	KOHS(Group.REST, ZScene.KOHS, null);

	enum Group {
		GAME, INVENTORY, REST
	}

	final Group group;
	final ZIcon icon;
	/** The mod whose window this part opens; null for a part of this one. */
	final @Nullable CompanionMod companion;
	private final @Nullable CompatibilityFeature feature;

	BenchPart(final Group group, final ZIcon icon, final @Nullable CompatibilityFeature feature) {
		this.group = group;
		this.icon = icon;
		this.companion = null;
		this.feature = feature;
	}

	BenchPart(final Group group, final CompanionMod companion) {
		this.group = group;
		this.companion = companion;
		this.feature = null;
		// The icon it has in the list of mods.
		this.icon = (graphics, x, y, size, energy) -> {
			Identifier picture = ModIconLoader.iconFor(companion.modId());
			if (picture == null) {
				ZScene.TWEAKS.draw(graphics, x, y, size, energy);
				return;
			}
			int bob = Math.round((float) Math.sin(dev.zymekoh.kohsinventorytweaks.ui.ZMotion.seconds() * (2.0F + 7.0F * energy)) * (0.4F + energy));
			graphics.blit(RenderPipelines.GUI_TEXTURED, picture, x, y + bob, 0.0F, 0.0F, size, size, size, size);
		};
	}

	Component title() {
		return Component.translatable("screen.kohs_inventory_tweaks.bench.part." + this.name().toLowerCase(Locale.ROOT));
	}

	/** Whether it is here at all: a mod that is not installed has no door. */
	boolean exists() {
		return this.companion == null || this.companion.present();
	}

	/** Whether another mod keeps this part from working here; the issues list says which one. */
	boolean available() {
		return this.feature == null || CompatibilityIssueManager.isFeatureAvailable(this.feature);
	}

	/** Whether it can be opened now: what is drawn with your items, or over the world, waits for one. */
	boolean open() {
		return ZItems.real() || switch (this) {
			case SHAPE, COLOURS, BACKDROP, ITEMS, PLAYERS, AROUND -> false;
			default -> true;
		};
	}
}
