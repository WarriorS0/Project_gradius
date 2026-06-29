package game.gradius.graphics;

import engine.entity.Entity;
import engine.graphics.avatars.SpriteAvatar;
import engine.graphics.avatars.SpriteSheet;
import engine.graphics.avatars.SpriteSheet.SpriteSheetCuttingDimension;

public class MandibuleTopAvatar extends SpriteAvatar {

	private static final SpriteSheetCuttingDimension CUT = new SpriteSheetCuttingDimension(21, 51, 112, 80);

	public MandibuleTopAvatar(Entity entity) {
		super(entity, SpriteSheet.getSpriteSheet("src/game/gradius/graphics/Boss.png"), CUT, 1, 1);

	}
}
