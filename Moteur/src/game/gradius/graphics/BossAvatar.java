package game.gradius.graphics;

import engine.entity.Entity;
import engine.graphics.avatars.AnimationAvatar;
import engine.graphics.avatars.SpriteAvatar;
import oop.graphics.Graphics;

public class BossAvatar extends SpriteAvatar{

	public BossAvatar(Entity entity) {
		super(entity, "src/game/gradius/graphics/Boss.png", 1, 1);
	
	}
	
	@Override
	public void initImage(Graphics g) {
		super.initImage(g, 218, 140, 104, 128);
	}

}
