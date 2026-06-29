package game.gradius.graphics;

import engine.graphics.avatars.AnimationAvatar;
import engine.graphics.avatars.SpriteSheet;
import engine.graphics.avatars.SpriteSheet.SpriteSheetCuttingDimension;
import game.gradius.entity.Ship;
import oop.graphics.Graphics;

public class ShipAvatar extends AnimationAvatar {
	private static final String SPRITE_SHEET_PATH = "src/game/gradius/graphics/vic_viper.png";

	private enum State {
		LIVE(new SpriteSheetCuttingDimension[] { new SpriteSheetCuttingDimension(88, 13, 34, 18) }),
		DASH(new SpriteSheetCuttingDimension[] { new SpriteSheetCuttingDimension(53, 13, 34, 18),
				new SpriteSheetCuttingDimension(18, 13, 34, 18), new SpriteSheetCuttingDimension(158, 13, 34, 18),
				new SpriteSheetCuttingDimension(123, 13, 34, 18) }),
		DEAD(new SpriteSheetCuttingDimension[] { new SpriteSheetCuttingDimension(143, 91, 16, 14),
				new SpriteSheetCuttingDimension(161, 91, 18, 14) });

		SpriteSheetCuttingDimension[] cuts;

		State(SpriteSheetCuttingDimension[] frames) {
			this.cuts = frames;
		}
	}

	private final Ship ship;
	private State state;

	public ShipAvatar(Ship ship) {
		super(ship, SpriteSheet.getSpriteSheet(SPRITE_SHEET_PATH), State.LIVE.cuts, 1, 1);
		this.ship = ship;
		this.state = State.LIVE;
	}

	@Override
	public void paint(Graphics g) {
		boolean dashing = this.ship.dashAnimationPlaying();
		
		boolean dying = this.ship.deathAnimationPlaying() || this.ship.dead();
		
		if (dying && this.state != State.DEAD) {
			this.setCuts(State.DEAD.cuts);
			this.setPlayOnce(true);
			this.state = State.DEAD;
		} else if (dashing && !dying && this.state != State.DASH) {
			this.setCuts(State.DASH.cuts);
			this.setPlayOnce(false);
			this.state = State.DASH;
		} else if (!dashing && !dying && this.state != State.LIVE) {
			this.setCuts(State.LIVE.cuts);
			this.setPlayOnce(false);
			this.state = State.LIVE;
		}
		super.paint(g);
	}
}