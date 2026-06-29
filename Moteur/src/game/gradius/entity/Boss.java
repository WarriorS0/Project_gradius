package game.gradius.entity;

import engine.entity.Entity;
import engine.gal.GALBot;
import engine.gal.arguments.Category;
import engine.geometry.Grid;
import engine.geometry.ISU;
import engine.shape.Circle;
import game.gradius.graphics.BossAvatar;
import game.gradius.graphics.MandibuleBottomAvatar;
import game.gradius.graphics.MandibuleTopAvatar;
import game.gradius.stunt.BasicStunt;
import game.gradius.stunt.BossStunt;
import game.gradius.stunt.MandibuleStunt;

public class Boss extends Entity {
	private static final double STARTING_OPEN_AMOUNT = 5.3;

	private double base_speed;

	public final Mandibule mandibuleTop;
	public final Mandibule mandibuleBottom;
	public double openAmount;
	private double maxOpenAmount;
	public double minOpenAmount;

	public Boss(double speed) {
		super("Boss");
		base_speed = speed;

		setStep(ISU.new Dimension(CM_PER_CELL, CM_PER_CELL));
		category(Category.Adversary);

		place(GRID.new Position(5, GRID.height() / 2));

		mandibuleTop = new Mandibule(this, true);
		mandibuleBottom = new Mandibule(this, false);

		this.openAmount = STARTING_OPEN_AMOUNT;
		this.minOpenAmount = this.openAmount;
		this.maxOpenAmount = this.openAmount;

		// boss.openMandibules();
		MODEL.add(mandibuleTop);
		MODEL.add(mandibuleBottom);
		MODEL.add(this);
		BasicStunt sm1 = new MandibuleStunt(MODEL, mandibuleTop);
		BasicStunt sm2 = new MandibuleStunt(MODEL, mandibuleBottom);
		sm1.setLinearSpeed(ISU.new Vector(base_speed, 0));
		sm2.setLinearSpeed(ISU.new Vector(base_speed, 0));

		BossStunt bossStunt = new BossStunt(MODEL, this);
		bossStunt.setBaseLinearSpeed(base_speed, 0);

		GALBot bossBot = new GALBot(this);
		this.bot(bossBot);

		mandibuleTop.placeRelativeTo(this);
		mandibuleBottom.placeRelativeTo(this);

		VIEW.add(new MandibuleTopAvatar(mandibuleTop));
		VIEW.add(new MandibuleBottomAvatar(mandibuleBottom));
		VIEW.add(new BossAvatar(this));

	}

	@Override
	protected void setBounding() {
		clearBounding();

		setSize(ISU.new Dimension(40 * CM_PER_CELL, 30.0 * CM_PER_CELL));
		addBounding(new Circle(center(), size().y() / 2));
		this.maxOpenAmount = size().y() / 16;
	}

//	public void openMandibules() {
//		for(Mandibule m : mandibules) {
//			if(m!=null) {
//				m.openMandibule();
//			}
//		}
//	}
//	public void closeMandibules() {
//		for(Mandibule m : mandibules) {
//			if(m!=null) {
//				m.closeMandibule();
//			}
//		}
//	}

//	private void syncMandibules() {
//		for(Mandibule m : mandibules) {
//			if(!m.dead()) {
//				m.placeRelativeTo(this);
//			}
//		}
//	}

	// LIFE
	@Override
	public void kill() {
		if (dead()) {
			return;
		}

		super.kill();

		mandibuleTop.kill();
		mandibuleBottom.kill();
	}

	// MOVEMENT

	@Override
	public void place(Grid.Position position) {
		super.place(position);
		// syncMandibules();
	}

	@Override
	public void place(ISU.Coord center) {
		super.place(center);
		// syncMandibules();
	}

	@Override
	public void translate(ISU.Vector v) {
		super.translate(v);
		// syncMandibules();
	}

	@Override
	public void translate(Grid.Vector v) {
		super.translate(v);
		// syncMandibules();
	}

	public void collisionsWithMandibule() {
		//les mandibules doivent se refermer petit à petit automatiquement
		// le joueur ne peut attaquer le boss que quand les mandibules sont ouvertes.
		if (openAmount < this.maxOpenAmount)
			this.openAmount += 0.1;
		else {
			this.openAmount = maxOpenAmount;
		}
		
		//ça ne marche pas.
		this.updateOrientation(mandibuleTop);
		this.updateOrientation(mandibuleBottom);
	}

	private void updateOrientation(Mandibule m) {
		m.setOrientation(this.orientation()+(openAmount-STARTING_OPEN_AMOUNT));
	}

}
