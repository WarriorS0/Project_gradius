package game.gradius.graphics;

import engine.entity.Entity;
import engine.graphics.avatars.SpriteAvatar;
import engine.graphics.avatars.SpriteSheet;
import engine.graphics.avatars.SpriteSheet.SpriteSheetCuttingDimension;

public class BossAvatar extends SpriteAvatar {

	private static final SpriteSheetCuttingDimension CUT = new SpriteSheetCuttingDimension(218, 140, 104, 128);

	public BossAvatar(Entity entity) {
		super(entity, SpriteSheet.getSpriteSheet("src/game/gradius/graphics/Boss.png"), CUT, 1, 1, ZORDER_BOSS);

	}

}
