package dev.zymekoh.kohsinventorytweaks.screen;

/**
 * Proves the bench at every size from 320x240 to 1400x800, with narrow and wide part names: nothing leaves the
 * window, nothing overlaps, every part can be touched and the inventory is either large enough to read or gone.
 *
 *   gradlew benchLayoutCheck
 */
public final class BenchLayoutCheck {
	private static long checks;

	public static void main(final String[] args) {
		int withoutStage = 0;
		int sizes = 0;
		for (int words : new int[] {24, 46, 80, 140}) {
			// Every part, without the other mod inside (26.4), and with one more than there is.
			for (int[] groups : new int[][] {{2, 9, 2}, {3, 9, 2}, {4, 9, 2}}) {
				int parts = groups[0] + groups[1] + groups[2];
				for (int width = 320; width <= 1400; width += width < 700 ? 1 : 7) {
					for (int height = 240; height <= 800; height += height < 420 ? 1 : 7) {
						sizes++;
						BenchLayout l = BenchLayout.fit(width, height, groups, words);
						String at = width + "x" + height + " parts " + parts + " words " + words;
						BenchLayout.Box window = new BenchLayout.Box(0, 0, width, height);
						for (BenchLayout.Box box : new BenchLayout.Box[] {l.bar(), l.rail(), l.options(), l.list()}) {
							check(!box.empty() && inside(box, window), at, "a panel leaves the window: " + box);
						}
						check(apart(l.bar(), l.rail()) && apart(l.bar(), l.options()) && apart(l.rail(), l.options()), at, "two panels overlap");
						check(inside(l.list(), l.options()), at, "the list leaves its panel");
						check(l.list().height() >= 120 && l.list().width() >= 140, at, "the list is too small: " + l.list());
						for (int group = 0; group < groups.length; group++) {
							check(inside(l.group(group), l.rail()) && (group == 0 || apart(l.group(group - 1), l.group(group))), at, "group " + group + " of the rail");
						}
						for (int part = 0; part < parts; part++) {
							BenchLayout.Box cell = l.part(part);
							check(inside(cell, l.rail()) && cell.height() >= 12 && cell.width() >= 14, at, "part " + part + " cannot be touched: " + cell);
						}
						if (l.stage().empty()) {
							withoutStage++;
							continue;
						}
						check(inside(l.stage(), window) && apart(l.stage(), l.rail()) && apart(l.stage(), l.options()) && apart(l.stage(), l.bar()), at, "the stage overlaps");
						check(inside(l.view(), l.stage()) && inside(l.caption(), l.stage()) && inside(l.targets(), l.stage()), at, "something leaves the stage");
						check(apart(l.view(), l.caption()) && apart(l.caption(), l.targets()), at, "the stage's lines overlap");
						float[] place = l.fitted(176, 166, 2.0F);
						check(place[2] >= 0.4F, at, "the inventory is too small: " + place[2]);
						check(place[0] >= l.view().x() - 1 && place[1] >= l.view().y() - 1
							&& place[0] + 176 * place[2] <= l.view().right() + 1 && place[1] + 166 * place[2] <= l.view().bottom() + 1, at, "the inventory leaves its view");
					}
				}
			}
		}
		System.out.println("PASS: " + checks + " checks over " + sizes + " sizes; " + withoutStage + " of them have no room for the inventory");
	}

	private static void check(final boolean ok, final String at, final String what) {
		checks++;
		if (!ok) {
			throw new AssertionError(at + ": " + what);
		}
	}

	private static boolean inside(final BenchLayout.Box box, final BenchLayout.Box outer) {
		return box.x() >= outer.x() && box.y() >= outer.y() && box.right() <= outer.right() && box.bottom() <= outer.bottom();
	}

	private static boolean apart(final BenchLayout.Box a, final BenchLayout.Box b) {
		return a.right() <= b.x() || b.right() <= a.x() || a.bottom() <= b.y() || b.bottom() <= a.y();
	}
}
