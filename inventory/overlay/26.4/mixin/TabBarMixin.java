package dev.zymekoh.kohsinventorytweaks.mixin;

import com.google.common.collect.ImmutableList;
import dev.zymekoh.kohsinventorytweaks.inventory.ShiftedTabs;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Creative tabs that moved with their half of a split panel are pressed where they are drawn. */
@Mixin(TabNavigationBar.class)
public abstract class TabBarMixin implements ShiftedTabs {
	@Shadow
	@Final
	protected ImmutableList<TabButton> tabButtons;

	@Unique private int[] kohsInventoryTweaks$home;
	@Unique private boolean kohsInventoryTweaks$shifted;

	@Override
	public void kohsInventoryTweaks$shiftTabs(final int panelLeft, final IntUnaryOperator shift) {
		if (this.kohsInventoryTweaks$home == null) {
			this.kohsInventoryTweaks$home = this.tabButtons.stream().mapToInt(TabButton::getX).toArray();
		}
		this.kohsInventoryTweaks$shifted = false;
		for (int index = 0; index < this.tabButtons.size(); index++) {
			int home = this.kohsInventoryTweaks$home[index];
			int moved = shift.applyAsInt(home - panelLeft);
			this.tabButtons.get(index).setX(home + moved);
			this.kohsInventoryTweaks$shifted |= moved != 0;
		}
	}

	@Inject(method = "isMouseOver", at = @At("HEAD"), cancellable = true)
	private void kohsInventoryTweaks$whereTheTabsAre(final double mouseX, final double mouseY, final CallbackInfoReturnable<Boolean> callbackInfo) {
		if (!this.kohsInventoryTweaks$shifted) {
			return;
		}
		for (TabButton tab : this.tabButtons) {
			if (tab.getRectangle().containsPoint((int) mouseX, (int) mouseY)) {
				callbackInfo.setReturnValue(true);
				return;
			}
		}
		callbackInfo.setReturnValue(false);
	}
}
