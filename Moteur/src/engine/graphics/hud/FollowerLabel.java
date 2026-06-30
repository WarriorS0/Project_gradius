package engine.graphics.hud;

import java.util.function.Supplier;

import engine.entity.Entity;
import engine.geometry.ISU;
import engine.graphics.View;
import game.Game;
import oop.graphics.Color;
import oop.graphics.Graphics;

public class FollowerLabel extends Label implements IFollower {

	protected static final double CM_PER_CELL;
	protected static final View VIEW;
	protected static final ISU ISU;
	static {
		Game game = Game.game();
		CM_PER_CELL = game.cmPerCell;
		VIEW = game.view;
		ISU = game.isu;
	}

	protected Entity target;
	protected boolean mustBeDeleted;
	protected PixelCoordinate lastPos;
	protected boolean isDebug;

	public FollowerLabel(String text, Entity target, PixelCoordinate offset, Color color, boolean isDebug) {
		this(() -> text, target, offset, color, isDebug);
	}

	public FollowerLabel(Supplier<String> text, Entity target, PixelCoordinate offset, Color color, boolean isDebug) {
		this(text, target, offset, true, Label.DEFAULT_FONT_NAME, Label.DEFAULT_FONT_SIZE, Label.DEFAULT_FONT_STYLE,
				color, true, isDebug);
	}

	public FollowerLabel(Supplier<String> text, Entity target, PixelCoordinate offset, boolean visible, String fontName,
			int fontSize, int fontStyle, Color color, boolean centeredText, boolean isDebug) {
		super(text, new PixelCoordinate(0, 0), new PixelCoordinate(0, 0), visible, fontName, fontSize, fontStyle, color,
				centeredText, isDebug);
		this.target = target;
		this.offset = offset;
		this.lastPos = new PixelCoordinate(0, 0);
		this.mustBeDeleted = false;
	}

	public static ISU.Coord center(ISU.Coord c) {
		return ISU.new Coord(c.x() + CM_PER_CELL / 2.0, c.y() + CM_PER_CELL / 2.0);
	}

	@Override
	public void update(int canvasWidth, int canvasHeigh) {
		// target shouldn't be null in the first place
		if (target == null || target.dead()) {
			setVisibility(false); // label will be deleted if target is dead.
			this.mustBeDeleted = true;
			return;
		}

		// On vise le centre de l'entité (entities are placed by their top-left
		// corner, so add half a cell to reach the middle).
		ISU.Coord eCenter = target.center();
		ISU.Coord center = center(eCenter);

		PixelCoordinate screen = VIEW.worldToScreen(center);

		if (screen == null) {
			if (LOGGING && INFO)
				logger.info("Label visibility set to false because screen is null.");
			// on check quand même si on doit l'afficher si c'est un label de debug
			this.setVisibility(false);
		} else {
			lastPos = screen;
		}

		this.position = IHudElement.getNewPositionFromCurrentPositionAndOffset(lastPos, offset);

		super.update(canvasWidth, canvasHeigh);// on check si on doit l'afficher si c'est un label de debug
	}

	@Override
	public void draw(Graphics g) {
		if (target == null || target.dead() || this.mustBeDeleted) {
			return;
		}
		super.draw(g);
	}

	/**
	 * getter to check if the target entity is still alive
	 * 
	 * @return true if target entity is still alive
	 */
	@Override
	public boolean isTargetEntityStillAlive() {
		return this.target.alive();
	}

	@Override
	public boolean mustBeDeleted() {
		return this.mustBeDeleted;
	}

	@Override
	public Entity getTarget() {
		return this.target;
	}
}