package game.gradius.entity;

import engine.entity.Entity;
import engine.gal.arguments.Category;
import engine.geometry.ISU;
import engine.shape.Circle;
//import engine.shape.Rect;

public abstract class DragonPart extends Entity{
	public DragonPart(String name, ISU.Dimension size) {
		super(name);
		setSize(size);
		category(Category.Adversary);
	}

	@Override
	protected void setBounding() {
		clearBounding();

		addBounding(new Circle(center(),size().x()/2));//new Rect(center(), size(), orientation()));
	}
}
