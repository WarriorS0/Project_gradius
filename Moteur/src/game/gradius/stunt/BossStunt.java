package game.gradius.stunt;

import java.util.List;

import engine.entity.Entity;
import engine.gal.CompositeGALStunt;
import engine.gal.arguments.Direction;
import engine.move.Model;
import game.gradius.entity.Boss;
import game.gradius.entity.Mandibule;

public class BossStunt extends CompositeGALStunt {

	Boss boss;
	Mandibule mt;
	Mandibule mb;

	public BossStunt(Model model, Boss boss) {
		super(model, boss, List.of(boss.mandibuleTop, boss.mandibuleBottom));
		this.mt = boss.mandibuleTop;
		this.mb = boss.mandibuleBottom;
		this.boss = boss;
	}

	@Override
	public void tick(double elapsed_s) {
		super.tick(elapsed_s);
		if (model.viewPort() != null)
			model.viewPort().confine(entity);

		// Ease the jaws open (attack) or closed (defense) based on the GAL phase,
		// then reposition the mandibles so their offset and orientation follow the
		// new openAmount.
		boss.updateMandibules(elapsed_s);

		mt.placeRelativeTo(boss);
		mb.placeRelativeTo(boss);
	}

	@Override
	public boolean startThrowing(Direction direction, double intensity) {
		System.out.println("PEW!");
		if (projectileSpawner() == null) {
			System.out.println("projectileSpawner is null !");
			return false;
		}

		double current_time = System.currentTimeMillis();
		elapsed = current_time - last_time;
		if (elapsed > expected_time) {

			projectileSpawner().spawnFrom(entity, direction, intensity);
			for (Entity subEntity : subEntities) {
				if (!subEntity.dead()) {
					projectileSpawner().spawnFrom(subEntity, direction, intensity);
				}
			}
			last_time = current_time;
		}
		return true;
	}

	@Override
	protected void collision(Entity other) {
		// on fait rien, surtout on coupe pas la vitesse sinon ça pose problème avec la
		// synchronisation du reste du corps du boss
	}

	@Override
	protected void collision(List<Entity> entities) {
		// on fait rien, surtout on coupe pas la vitesse sinon ça pose problème avec la
		// synchronisation du reste du corps du boss
	}
}
