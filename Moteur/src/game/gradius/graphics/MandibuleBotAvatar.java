package game.gradius.graphics;

import engine.entity.Entity;
import engine.graphics.avatars.SpriteAvatar;
import oop.graphics.Graphics;

public class MandibuleBotAvatar extends  SpriteAvatar{
	public MandibuleBotAvatar(Entity entity) {
		super(entity, "src/game/gradius/graphics/Boss.png", 1, 1);
	
	}
	
	@Override
	public void initImage(Graphics g) {
		super.initImage(g, 36, 636, 112, 80);
	}

}

