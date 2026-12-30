package dev.zymekoh.kohsinventorytweaks.screen;

/**
 * Where everything on the bench goes, in GUI pixels: a bar on top, the parts in a rail on the left, the
 * inventory in the middle and the chosen part's options on the right. Nothing overlaps and nothing leaves the
 * window at any size Minecraft allows; {@code BenchLayoutCheck} proves it over every size from 320x240 up.
 *
 * <p>With less room the rail loses its words before the inventory loses its place, and the inventory shrinks
 * before the options do. Pure Java, so the check runs without the game.</p>
 */
record BenchLayout(
	Box bar,
	Box rail,
	Box stage,
	Box view,
	Box caption,
	Box targets,
	Box options,
	Box list,
	boolean railWords,
	int cell,
	int[] groups,
	int gap
) {
	record Box(int x, int y, int width, int height) {
		int right() {
			return this.x + this.width;
		}

		int bottom() {
			return this.y + this.height;
		}

		boolean contains(final double px, final double py) {
			return px >= this.x && px < this.right() && py >= this.y && py < this.bottom();
		}

		boolean empty() {
			return this.width <= 0 || this.height <= 0;
		}
	}

	/** Below this the inventory could not be told apart, and the options take its room. */
	private static final int SMALLEST_STAGE = 84;

	/**
	 * @param groups how many parts each group of the rail has
	 * @param widestWord the widest part name, in GUI pixels
	 */
	static BenchLayout fit(final int width, final int height, final int[] groups, final int widestWord) {
		int margin = width < 420 || height < 260 ? 4 : 8;
		int barHeight = height < 260 ? 18 : 22;
		Box bar = new Box(margin, margin, Math.max(1, width - margin * 2), barHeight);
		int top = bar.bottom() + margin;
		int body = Math.max(1, height - margin - top);

		int parts = 0;
		for (int group : groups) {
			parts += group;
		}
		int gap = body < 250 ? 2 : 6;
		int cell = Math.max(6, Math.min(24, (body - gap * (groups.length - 1)) / Math.max(1, parts)));
		boolean words = width >= 560 && cell >= 14;
		int railWidth = words ? Math.max(70, Math.min(120, widestWord + 36)) : Math.max(14, cell + 4);
		Box rail = new Box(margin, top, railWidth, body);

		int room = Math.max(1, width - margin - (rail.right() + margin));
		int optionsWidth = Math.max(Math.min(room, 160), Math.min(264, room * 45 / 100));
		int stageWidth = room - optionsWidth - margin;
		if (stageWidth < SMALLEST_STAGE) {
			optionsWidth = room;
			stageWidth = 0;
		}
		Box options = new Box(width - margin - optionsWidth, top, optionsWidth, body);
		Box list = new Box(options.x + 4, options.y + 20, Math.max(1, options.width - 8), Math.max(1, options.height - 24));

		Box stage = new Box(rail.right() + margin, top, Math.max(0, stageWidth), stageWidth == 0 ? 0 : body);
		int captionHeight = body < 200 ? 12 : 14;
		int targetsHeight = body < 200 ? 18 : 22;
		Box targets = new Box(stage.x + 4, Math.max(top, stage.bottom() - targetsHeight - 3), Math.max(0, stage.width - 8), stage.empty() ? 0 : targetsHeight);
		Box caption = new Box(stage.x + 4, targets.y - captionHeight, targets.width, stage.empty() ? 0 : captionHeight);
		Box view = new Box(stage.x + 5, top + 5, Math.max(0, stage.width - 10), stage.empty() ? 0 : Math.max(1, caption.y - 2 - (top + 5)));
		return new BenchLayout(bar, rail, stage, view, caption, targets, options, list, words, cell, groups, gap);
	}

	/** The rail cell of part {@code index}, counted through the groups. */
	Box part(final int index) {
		int before = 0;
		int group = 0;
		while (group < this.groups.length - 1 && index >= before + this.groups[group]) {
			before += this.groups[group];
			group++;
		}
		return new Box(this.rail.x, this.rail.y + index * this.cell + group * this.gap, this.rail.width, this.cell);
	}

	/** The plate one group of the rail stands on. */
	Box group(final int group) {
		int before = 0;
		for (int index = 0; index < group; index++) {
			before += this.groups[index];
		}
		return new Box(this.rail.x, this.rail.y + before * this.cell + group * this.gap, this.rail.width, this.groups[group] * this.cell);
	}

	/** The largest place in the view for a picture of this size: its left, top and scale, whole pixels when it can. */
	float[] fitted(final int width, final int height, final float largest) {
		float scale = Math.min(largest, Math.min(this.view.width / (float) width, this.view.height / (float) height));
		scale = Math.max(0.1F, scale);
		return new float[] {
			Math.round(this.view.x + (this.view.width - width * scale) / 2.0F),
			Math.round(this.view.y + (this.view.height - height * scale) / 2.0F),
			scale
		};
	}
}
