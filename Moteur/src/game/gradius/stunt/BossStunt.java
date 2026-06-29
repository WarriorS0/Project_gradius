package game.gradius.stunt;

import java.util.List;

import engine.entity.Entity;
import engine.gal.CompositeGALStunt;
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
		mt.placeRelativeTo(boss);
		mb.placeRelativeTo(boss);

		// se referme progressivement, voir pour utiliser le delta (elapsed_s) pour
		// faire un truc fonctionnel, actuellemnt ça se referme beaucoup trop vite.
		// il faudrait pouvoir dire, on referme de 1 toute les secondes. Chaque tick
		// c'est trop.
		if(boss.openAmount>boss.minOpenAmount) {
			boss.openAmount -= 0.01;
		}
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
