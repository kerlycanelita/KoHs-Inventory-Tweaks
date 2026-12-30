package dev.zymekoh.kohsinventorytweaks.mixin;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("leftPos")
	int kohsInventoryTweaks$getLeftPos();

	@Accessor("topPos")
	int kohsInventoryTweaks$getTopPos();

	@Accessor("leftPos")
	void kohsInventoryTweaks$setLeftPos(int value);

	@Accessor("topPos")
	void kohsInventoryTweaks$setTopPos(int value);

	@Accessor("isQuickCrafting")
	boolean kohsInventoryTweaks$isQuickCrafting();

	@Accessor("imageWidth")
	int kohsInventoryTweaks$getImageWidth();

	@Accessor("imageHeight")
	int kohsInventoryTweaks$getImageHeight();

	@Accessor("titleLabelX")
	int kohsInventoryTweaks$getTitleLabelX();

	@Accessor("titleLabelX")
	void kohsInventoryTweaks$setTitleLabelX(int value);

	@Accessor("titleLabelY")
	int kohsInventoryTweaks$getTitleLabelY();

	@Accessor("titleLabelY")
	void kohsInventoryTweaks$setTitleLabelY(int value);

	@Invoker("getHoveredSlot")
	@Nullable SlotWidget kohsInventoryTweaks$getHoveredSlot();

	@Invoker("slotClicked")
	void kohsInventoryTweaks$slotClicked(@Nullable SlotWidget widget, int slotId, int button, ContainerInput input);
}
