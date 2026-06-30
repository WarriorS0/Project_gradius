package game.gradius.stunt;

import java.util.List;

import engine.entity.Entity;
import engine.move.BasicStunt;
import engine.move.Model;
import game.gradius.entity.Enemy;
import game.gradius.entity.Ship;

public class EnemyStunt extends BasicStunt {
	Enemy enemy;

	public EnemyStunt(Model model, Enemy enemy) {
		super(model, enemy);
		this.enemy = enemy;
	}

	@Override
	protected void collision(Entity other) {
		if (other.getClass() == Ship.class)
			enemy.kill();
	}

	@Override
	protected void collision(List<Entity> entities) {
		enemy.kill();
	}

}
