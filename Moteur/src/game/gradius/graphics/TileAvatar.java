package game.gradius.graphics;

import engine.geometry.ISU;
import engine.graphics.avatars.SpriteAvatar;
import engine.graphics.avatars.SpriteSheet;
import engine.move.ViewPort;
import oop.graphics.Graphics;

public class TileAvatar extends SpriteAvatar {

	private static final String SPRITESHEET_PATH = "src/game/gradius/graphics/background.png";

	private final Tile tile;
	private final ViewPort vp;

	public TileAvatar(Tile tile, ViewPort vp) {
		super(tile, SpriteSheet.getSpriteSheet(SPRITESHEET_PATH), tile.kind().cut, 1, 1);
		this.tile = tile;
		this.vp = vp;
	}

	@Override
	public void paint(Graphics g) {
		ISU.Coord coord = tile.center();

		if (coord == null) {
			return;
		}

		// Cull: skip tiles whose box does not overlap the view port. This is the
		// main optimization — only on-screen terrain is drawn.
		if (!overlapsViewPort(coord)) {
			return;
		}

//		ISU.Dimension size = tile.size();
//
//		int width = Math.max(1, cmToPixel(size.x()));
//		int height = Math.max(1, cmToPixel(size.y()));
//
//		int xCenter = cmToPixel(coord.x());
		int yCenter = cmToPixel(coord.y());
//
//		int xTopLeft = xCenter - width / 2;
//		int yTopLeft = yCenter - height / 2;

		if (!tile.isTopRow()) {
			// g.drawImage(tileSprite, xTopLeft, yTopLeft, width, height);
			super.paint(g);
		} else {
			// Mirror vertically around the tile center, draw once, restore.
			Object saved = g.getTransform();
			g.translate(0, yCenter);
			g.scale(1, -1);
			g.translate(0, -yCenter);
			// g.drawImage(tileSprite, xTopLeft, yTopLeft, width, height);
			super.paint(g);
			g.setTransform(saved);
		}

		// Optional collision-box overlay (cheap; only when debug is on).
//		if (showHitboxes) {
//			g.drawRect(xTopLeft, yTopLeft, width, height);
//		}
	}

	/**
	 * @return true if the tile's box overlaps the view port on both axes, taking
	 *         the toric geometry into account
	 */
	private boolean overlapsViewPort(ISU.Coord coord) {
		ISU.Dimension size = tile.size();
		double halfW = size.x() / 2.0;
		double halfH = size.y() / 2.0;

		// Test the tile's left/right and top/bottom extents; a tile is visible if
		// any of its spanning points falls inside the view port.
		return vp.isVisible(coord.x() - halfW, coord.y()) || vp.isVisible(coord.x() + halfW, coord.y())
				|| vp.isVisible(coord.x(), coord.y() - halfH) || vp.isVisible(coord.x(), coord.y() + halfH)
				|| vp.isVisible(coord.x(), coord.y());
	}
}