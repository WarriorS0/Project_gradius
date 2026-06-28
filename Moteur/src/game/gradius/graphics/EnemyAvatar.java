package game.gradius.graphics;

import engine.entity.Entity;
import engine.graphics.avatars.AnimationAvatar;
import engine.graphics.avatars.SpriteSheet;
import engine.graphics.avatars.SpriteSheet.SpriteSheetCuttingDimension;

public class EnemyAvatar extends AnimationAvatar {
	private static final String SPRITE_SHEET = "src/game/gradius/graphics/small_enemies.png";
	private static final SpriteSheetCuttingDimension[] CUTS = new SpriteSheetCuttingDimension[] {
			new SpriteSheetCuttingDimension(8, 21, 15, 15), new SpriteSheetCuttingDimension(24, 21, 15, 15),
			new SpriteSheetCuttingDimension(41, 21, 15, 15) };

	public EnemyAvatar(Entity entity) {
		super(entity, SpriteSheet.getSpriteSheet(SPRITE_SHEET), CUTS, 1, 1);
	}

}
