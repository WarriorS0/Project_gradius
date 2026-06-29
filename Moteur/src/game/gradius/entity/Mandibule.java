package game.gradius.entity;

import engine.entity.Entity;
import engine.gal.arguments.Category;
import engine.shape.Rect;

public class Mandibule extends Entity {
	

	public final boolean isTop;
	
	protected Boss owner;
	

	public Mandibule(Boss owner, boolean isTop) {
		super(((isTop) ? "Top" : "Bottom") + " mandibule");
		this.isTop = isTop;
		this.owner=owner;

		setSize(ISU.new Dimension(30 * CM_PER_CELL, 10 * CM_PER_CELL));
		setStep(ISU.new Dimension(CM_PER_CELL, CM_PER_CELL));
		category(Category.Adversary);

		place(GRID.new Position(5, GRID.height() / 2));
	}

	public Boss owner() {
		return owner;
	}
	
	public void placeRelativeTo(Entity anchor) {
		this.placeRelativeTo(anchor, -20 * CM_PER_CELL, isTop ? -owner.openAmount * CM_PER_CELL  : owner.openAmount * CM_PER_CELL);
	}

	@Override
	protected void setBounding() {
		clearBounding();

		addBounding(new Rect(center(), size(), orientation()));

	}

}
