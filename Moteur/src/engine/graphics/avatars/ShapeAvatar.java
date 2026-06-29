package engine.graphics.avatars;

import engine.entity.Entity;
import engine.geometry.ISU;
import oop.graphics.Color;
import oop.graphics.Graphics;
import oop.graphics.Graphics.Colors;

public class ShapeAvatar extends Avatar {

	public static final Color DEFAULT_BOX_COLOR = Colors.red;

	protected ShapeAvatar(Entity entity, int multX, int multY) {
		super(entity);
		this.multX = multX;
		this.multY = multY;
		this.colorShape = DEFAULT_BOX_COLOR; // default Color
	}

	private final Color colorShape;

	@Override
	public void paint(Graphics g) {

		ISU.Coord coord = entity.center();

		int xCenter = this.cmToPixel(coord.x());
		int yCenter = this.cmToPixel(coord.y());

		ISU.Dimension size = entity.size();

		int width = Math.max(1, this.cmToPixel(size.x())) * this.multX;
		int height = Math.max(1, this.cmToPixel(size.y())) * this.multY;

		int xTopLeft = xCenter - width / 2;
		int yTopLeft = yCenter - height / 2;

		g.setColor(colorShape);
		g.drawRect(xTopLeft, yTopLeft, width, height);

		double r = entity.size().x(); // radius de l'entité
		double a = Math.toRadians(entity.orientation()); // un trait dans la direction de l'orientation

		g.drawLine(xCenter, yCenter, (int) Math.round(xCenter + r * Math.cos(a)),
				(int) Math.round(yCenter + r * Math.sin(a)));
	}

	@Override
	public void updateAnimation(double delta_t) {
		// no animation
	}
}
