package game.gradius.entity;



import engine.entity.Entity;
import engine.gal.arguments.Category;
import engine.geometry.Grid.Position;
import engine.geometry.ISU.Coord;
import engine.geometry.ISU.Dimension;
import engine.shape.Rect;
import game.Game;

public class JetEngine extends Entity{

	private Ship owner;
	protected JetEngine() {
		super("JetEngine");

		double cell = Game.game().cmPerCell;

		setSize(isu.new Dimension(0.9 * cell, 0.30 * cell));
		setStep(isu.new Dimension(cell, cell));
		category(Category.Team);

		place(grid.new Position(5, grid.height() / 2));
	}

	@Override
	protected void setBounding() {
		clearBounding();

		addBounding(new Rect(center(), size(), orientation()));
	}

	public void attachTo(Ship owner) {
		if (owner == null) {
			throw new IllegalArgumentException("owner cannot be null");
		}

		this.owner = owner;

	}
	public void placeRelativeTo(Entity anchor) {
		if (anchor == null || anchor.center() == null) {
			throw new IllegalArgumentException("anchor must be placed before placing cannon");
		}

		double cell = Game.game().cmPerCell;

		double dx = -0.65 * cell;
		double dy =  0 * cell ;

		place(isu.new Coord(anchor.center().x() + dx, anchor.center().y() + dy));
	}
	
}
