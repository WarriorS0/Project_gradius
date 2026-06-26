package game.gradius.graphics;

import engine.entity.Entity;
import engine.graphics.avatars.AnimationAvatar;
import game.gradius.entity.Ship;
import oop.graphics.BufferedImage;
import oop.graphics.Graphics;

public class ShipAvatar extends AnimationAvatar {

	private BufferedImage[] aliveFrames;
	private BufferedImage[] dashFrames;
	private BufferedImage[] deathFrames;

	public ShipAvatar(Entity entity) {
		super(entity, "src/game/gradius/graphics/vic_viper.png", 1, 1);
	}

	@Override
	public void initImage(Graphics g) {
		// pas besoin de check if already init Image, this.initImage(g, ...) does it
		// already

		this.initImage(g, new ImageSpriteRect[] {

				new ImageSpriteRect(88, 13, 34, 18),

		});

		aliveFrames = frames;

		dashFrames = new BufferedImage[] { image.getSubimage(53, 13, 34, 18), image.getSubimage(18, 13, 34, 18),
				image.getSubimage(158, 13, 34, 18), image.getSubimage(123, 13, 34, 18) };

		deathFrames = new BufferedImage[] { image.getSubimage(143, 91, 16, 14), image.getSubimage(161, 91, 18, 14) };
	}

	@Override
	public void updateAnimation(double delta_t) {
		if (entity() instanceof Ship ship && ship.deathAnimationPlaying()) {
			frames = deathFrames;

			int index = (int) (ship.deathAnimationProgress() * deathFrames.length);
			frameIndex = Math.min(deathFrames.length - 1, index);

			return;
		}
		if (entity() instanceof Ship ship && ship.dashAnimationPlaying()) {
			frames = dashFrames;

			int index = (int) (ship.dashAnimationProgress() * dashFrames.length);
			frameIndex = Math.min(dashFrames.length - 1, index);

			return;
		}else {
			frames = aliveFrames;
			frameIndex = 0;
			time = 0.0;
		}

		if (frames != aliveFrames) {
			frames = aliveFrames;
			frameIndex = 0;
			time = 0.0;
		}

		super.updateAnimation(delta_t);
	}
}