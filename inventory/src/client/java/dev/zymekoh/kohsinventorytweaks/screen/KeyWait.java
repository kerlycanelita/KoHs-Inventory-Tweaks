package dev.zymekoh.kohsinventorytweaks.screen;

import dev.zymekoh.herzium.input.ResponseMeter;

/**
 * How long a hotbar key waits, timed in this window with the player's own keys: until the next frame, which is when
 * Herzium shows it, and until the next tick, which is when Minecraft does. Before the first key it says what was
 * measured while playing.
 */
final class KeyWait {
	private static final int KEPT = 9;
	private long pressedAt;
	private boolean seen = true;
	private boolean ticked = true;
	/** The key of the last press, 1 to 9; 0 before the first. */
	int key;
	float frame = -1.0F;
	float tick = -1.0F;
	/** The last presses, newest first: frame and tick of each. */
	final float[][] past = new float[KEPT][];
	/** Grows with every press, so whoever draws it knows there is a new one. */
	int presses;

	void press(final int slot, final long now) {
		if (this.frame >= 0.0F && this.tick >= 0.0F) {
			System.arraycopy(this.past, 0, this.past, 1, KEPT - 1);
			this.past[0] = new float[] {this.frame, this.tick};
		}
		this.pressedAt = now;
		this.key = slot + 1;
		this.frame = this.tick = -1.0F;
		this.seen = this.ticked = false;
		this.presses++;
	}

	/** This window is being drawn, and with it whatever the last key changed. */
	void drawn(final long now) {
		if (!this.seen) {
			this.seen = true;
			this.frame = (now - this.pressedAt) / 1.0e6F;
		}
	}

	void ticked(final long now) {
		if (!this.ticked) {
			this.ticked = true;
			this.tick = (now - this.pressedAt) / 1.0e6F;
		}
	}

	/** Something to show: a key pressed here, or the average of the ones pressed in play. */
	boolean known() {
		return this.key > 0 || ResponseMeter.averageTickMs() >= 0.0F;
	}

	float shownFrame() {
		return this.key > 0 ? this.frame : ResponseMeter.averageFrameMs();
	}

	float shownTick() {
		return this.key > 0 ? this.tick : ResponseMeter.averageTickMs();
	}
}
