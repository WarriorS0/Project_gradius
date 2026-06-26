package game.gradius.entity;

import engine.entity.Entity;
import engine.gal.arguments.Category;
import engine.geometry.Grid.Position;
import engine.geometry.ISU.Coord;
import engine.geometry.ISU.Dimension;
import engine.shape.Rect;
import game.Game;

public class Mandibule extends Entity{

	private final  MandibuleSlot slot;
	private Boss owner;
	public Mandibule(MandibuleSlot slot) {
		super(slot.name() +"Mandibule");
		this.slot = slot;
		
		double cell = Game.game().cmPerCell;

		setSize(isu.new Dimension(30 * cell, 10 * cell));
		setStep(isu.new Dimension(cell, cell));
		category(Category.Adversary);

		place(grid.new Position(5, grid.height() / 2));
	}

	
	public MandibuleSlot slot() {
		return slot;
	}

	
	public void attachTo(Boss owner) {
		if (owner == null) {
			throw new IllegalArgumentException("owner cannot be null");
		}
		this.owner = owner;
	}
	
	public Boss owner() {
		return owner;
	}
	
	public void placeRelativeTo(Entity anchor) {
		if (anchor == null || anchor.center() == null) {
			throw new IllegalArgumentException("anchor must be placed before placing cannon");
		}

		double cell = Game.game().cmPerCell;

		double dx = -20 * cell;
		double dy = slot.isTop() ? -5.3 * cell : 5.3 * cell;

		place(isu.new Coord(anchor.center().x() + dx, anchor.center().y() + dy));
	}
	
	
	@Override
	protected void setBounding() {
		clearBounding();
		
		addBounding(new Rect(center(), size(), orientation()));
		
		
	}

}
