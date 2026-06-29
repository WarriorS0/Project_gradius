package game.gradius.graphics;

import engine.graphics.avatars.SpriteAvatar;
import engine.graphics.avatars.SpriteSheet;
import engine.graphics.avatars.SpriteSheet.SpriteSheetCuttingDimension;
import game.gradius.entity.Mandibule;

public abstract class MandibuleAvatar extends SpriteAvatar {

	protected MandibuleAvatar(Mandibule m, SpriteSheetCuttingDimension cut) {
		super(m, SpriteSheet.getSpriteSheet("src/game/gradius/graphics/Boss.png"), cut, 1, 1);
	}

}
