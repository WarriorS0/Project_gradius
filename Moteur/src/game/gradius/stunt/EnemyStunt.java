package game.gradius.stunt;

import java.util.List;

import engine.entity.Entity;
import engine.move.Model;

public class EnemyStunt extends BasicStunt {

	public EnemyStunt(Model model, Entity entity) {
		super(model, entity);
	}

	@Override
	protected void collision(Entity other) {
		entity.kill();
	}

	@Override
	protected void collision(List<Entity> entities) {
		entity.kill();
	}

}
