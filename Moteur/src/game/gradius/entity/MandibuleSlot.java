package game.gradius.entity;

public enum MandibuleSlot {
	TOP, BOTTOM;

	public boolean isTop() {
		return this == TOP;
	}

	public boolean isBottom() {
		return this == BOTTOM;
	}
}
