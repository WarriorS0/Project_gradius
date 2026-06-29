package game.gradius.graphics;

import engine.entity.Entity;
import engine.graphics.avatars.SpriteAvatar;
import engine.graphics.avatars.SpriteSheet;
import engine.graphics.avatars.SpriteSheet.SpriteSheetCuttingDimension;

public class MandibuleBottomAvatar extends  SpriteAvatar{
	
	private static final SpriteSheetCuttingDimension CUT = new SpriteSheetCuttingDimension(36, 636, 112, 80);

	public MandibuleBottomAvatar(Entity entity) {
		super(entity, SpriteSheet.getSpriteSheet("src/game/gradius/graphics/Boss.png"), CUT, 1, 1);

	}

}

