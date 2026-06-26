package game.gradius.graphics;

import engine.entity.Entity;
import engine.graphics.avatars.AnimationAvatar;

import oop.graphics.Graphics;

public class JetEngineAvatar extends AnimationAvatar {

	public JetEngineAvatar(Entity entity) {
		super(entity, "src/game/gradius/graphics/vic_viper.png", 1, 1);

	}

	@Override
	public void initImage(Graphics g) {
		// pas besoin de check if already init Image, this.initImage(g, ...) does it
		// already
		this.initImage(g, new ImageSpriteRect[] { new ImageSpriteRect(5, 17, 12, 8), new ImageSpriteRect(5, 29, 12, 8),
				new ImageSpriteRect(5, 42, 12, 8) });
	}

}
