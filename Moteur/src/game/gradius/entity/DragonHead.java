package game.gradius.entity;

import engine.shape.Circle;
import game.Game;

class DragonHead extends DragonPart {

	public DragonHead() {
		super("dragon_head", Game.game().isu.new Dimension(25, 25));
	}

	@Override
	protected void setBounding() {
		clearBounding();
		addBounding(new Circle(center(), size().x() / 3));// new Rect(center(), size(), orientation()));
	}

}