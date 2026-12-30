package dev.zymekoh.kohsinventorytweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.zymekoh.kohsinventorytweaks.inventory.NextGenCreative;
import dev.zymekoh.kohsinventorytweaks.inventory.ShiftedTabs;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Creative inventory, laid out and drawn by {@link NextGenCreative} when a style is chosen. In
 * 26.4 a slot's widget takes its place when it is made, so the slots move just before; and the tabs
 * are widgets of their own, moved once the tab that shows is known.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class NextGenCreativeMixin {
	private static final int VANILLA_MODEL_X = 73;
	private static final int VANILLA_MODEL_Y = 6;

	@Shadow
	private static CreativeModeTab selectedTab;
	@Shadow
	private @Nullable List<Slot> originalSlots;
	@Shadow
	private TabNavigationBar tabBarTop;
	@Shadow
	private TabNavigationBar tabBarBottom;

	@Inject(method = "updateSlotWidgets", at = @At("HEAD"))
	private void kohsInventoryTweaks$moveSlots(final CallbackInfo callbackInfo) {
		// The screen makes its widgets once before its tab is built, with the slots of another tab.
		if (selectedTab.getType() != CreativeModeTab.Type.INVENTORY || this.originalSlots != null) {
			NextGenCreative.apply((CreativeModeInventoryScreen) (Object) this);
		}
	}

	@Inject(method = "showTab", at = @At("RETURN"))
	private void kohsInventoryTweaks$tabsStayWithTheirHalf(final CreativeModeTab tab, final CallbackInfo callbackInfo) {
		this.moveTabs(this.tabBarTop);
		this.moveTabs(this.tabBarBottom);
	}

	@Unique
	private void moveTabs(final @Nullable TabNavigationBar bar) {
		if (bar != null) {
			CreativeModeInventoryScreen screen = (CreativeModeInventoryScreen) (Object) this;
			((ShiftedTabs) bar).kohsInventoryTweaks$shiftTabs(
				((AbstractContainerScreenAccessor) screen).kohsInventoryTweaks$getLeftPos(), x -> NextGenCreative.tabShift(screen, x));
		}
	}

	@Inject(method = "extractLabels", at = @At("HEAD"), cancellable = true)
	private void kohsInventoryTweaks$noTitleWithoutAPanel(final GuiGraphicsExtractor graphics, final CallbackInfo callbackInfo) {
		if (NextGenCreative.isFloating((CreativeModeInventoryScreen) (Object) this)) {
			callbackInfo.cancel();
		}
	}

	@WrapOperation(
		method = "extractBackground",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"
		)
	)
	private void kohsInventoryTweaks$drawLayoutPanel(
		final GuiGraphicsExtractor graphics,
		final GuiPipeline pipeline,
		final Identifier texture,
		final int x,
		final int y,
		final float u,
		final float v,
		final int width,
		final int height,
		final int textureWidth,
		final int textureHeight,
		final Operation<Void> original
	) {
		if (!NextGenCreative.drawPanel(graphics, (CreativeModeInventoryScreen) (Object) this, pipeline, texture, selectedTab, x, y)) {
			original.call(graphics, pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight);
		}
	}

	@WrapOperation(
		method = "extractBackground",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
		)
	)
	private void kohsInventoryTweaks$moveScrollbarHandle(
		final GuiGraphicsExtractor graphics,
		final GuiPipeline pipeline,
		final Identifier sprite,
		final int x,
		final int y,
		final int width,
		final int height,
		final Operation<Void> original
	) {
		int moved = x - 175 + NextGenCreative.scrollbarX((CreativeModeInventoryScreen) (Object) this);
		original.call(graphics, pipeline, sprite, moved, y, width, height);
	}

	@WrapOperation(
		method = "extractBackground",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/social/EntityPortraitWidget;extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFLnet/minecraft/world/entity/Entity;)V"
		)
	)
	private void kohsInventoryTweaks$moveModel(
		final GuiGraphicsExtractor graphics,
		final int x0,
		final int y0,
		final int x1,
		final int y1,
		final float size,
		final float offsetY,
		final Entity entity,
		final Operation<Void> original
	) {
		int[] box = NextGenCreative.modelBox((CreativeModeInventoryScreen) (Object) this);
		if (box == null) {
			original.call(graphics, x0, y0, x1, y1, size, offsetY, entity);
		} else if (box[4] > 0) {
			int left = x0 - VANILLA_MODEL_X;
			int top = y0 - VANILLA_MODEL_Y;
			original.call(graphics, left + box[0], top + box[1], left + box[2], top + box[3], (float) box[4], offsetY, entity);
		}
	}

	@Inject(method = "insideScrollbar", at = @At("HEAD"), cancellable = true)
	private void kohsInventoryTweaks$scrollbarWhereItIsDrawn(final double x, final double y, final CallbackInfoReturnable<Boolean> callbackInfo) {
		CreativeModeInventoryScreen screen = (CreativeModeInventoryScreen) (Object) this;
		int left = ((AbstractContainerScreenAccessor) screen).kohsInventoryTweaks$getLeftPos();
		int top = ((AbstractContainerScreenAccessor) screen).kohsInventoryTweaks$getTopPos();
		int scrollLeft = left + NextGenCreative.scrollbarX(screen);
		callbackInfo.setReturnValue(x >= scrollLeft && y >= top + 18 && x < scrollLeft + 14 && y < top + 130 && selectedTab.canScroll());
	}

	@ModifyExpressionValue(method = "hasClickedOutside", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;hasClickedOutside(DD)Z"))
	private boolean kohsInventoryTweaks$outsideTheLayout(
		final boolean vanilla,
		@Local(argsOnly = true, ordinal = 0) final double mouseX,
		@Local(argsOnly = true, ordinal = 1) final double mouseY
	) {
		CreativeModeInventoryScreen screen = (CreativeModeInventoryScreen) (Object) this;
		AbstractContainerScreenAccessor access = (AbstractContainerScreenAccessor) screen;
		return NextGenCreative.clickedOutside(screen, vanilla, mouseX, mouseY, access.kohsInventoryTweaks$getLeftPos(), access.kohsInventoryTweaks$getTopPos());
	}
}
