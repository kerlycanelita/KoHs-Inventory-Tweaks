package dev.zymekoh.kohsinventorytweaks.inventory;

import java.util.function.IntUnaryOperator;

/** A row of Creative tabs whose tabs can stand away from where Vanilla put them. */
public interface ShiftedTabs {
	/** Moves each tab by what {@code shift} answers for the x Vanilla gave it, counted from the panel. */
	void kohsInventoryTweaks$shiftTabs(int panelLeft, IntUnaryOperator shift);
}
