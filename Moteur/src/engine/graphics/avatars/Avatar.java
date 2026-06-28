package engine.graphics.avatars;

import engine.entity.Entity;
import engine.graphics.View;
import game.Game;
import oop.graphics.Graphics;

public abstract class Avatar {

	protected static final double pixelPerCm;
	public final static int MIN_ZORDER; // compris
	public final static int MAX_ZORDER;// compris, donc de 0 à 9
	static {
		pixelPerCm = Game.game().pixelPerCm;
		MIN_ZORDER = 0;
		MAX_ZORDER = 9;
	}

	protected Entity entity;
	private int z_order;

	private View view;

	int multX, multY;

	public int z_order() {
		return z_order;
	}

	public void set_z_order(int z_order) {
		if (z_order > MAX_ZORDER)
			throw new IllegalArgumentException("The maximum Z_order is " + MAX_ZORDER);
		if (z_order < MIN_ZORDER)
			throw new IllegalArgumentException("The minimum Z_order is " + MIN_ZORDER);

		if (this.z_order == z_order)
			return;

		int old = this.z_order;
		this.z_order = z_order;

		if (view != null)
			view.onZOrderChanged(this, old);
	}

	public void setView(View view) {
		this.view = view;
	}

	protected Avatar(Entity entity) {
		this.entity = entity;
		z_order = 0;
	}

	public Entity entity() {
		return entity;
	}

	public boolean dead() {
		return entity != null && entity.dead();
	}

	public void kill() {
		if (entity != null) {
			entity.kill();
		}
	}

	public void revive() {
		if (entity != null) {
			entity.revive();
		}
	}

	protected int cmToPixel(double value) {
		return (int) Math.round(value * pixelPerCm);
	}
	
	public abstract void paint(Graphics g);
	public abstract void updateAnimation(double delta_t);

	/**
	 * Attention à bien optimiser les appels à initSPriteSheet car c'est ça qui pète
	 * les perfs.
	 * 
	 * @param g el graphics objecto
	 * 
	 * @throws new an exception if already initialized, shoud never happened, check
	 *             if already initialized before calling this function
	 */
//	public void initSpriteSheet(Graphics g) throws SpriteAlreadyInitializedException {
//		if (hasBeenInitialized) {
//			throw new SpriteAlreadyInitializedException(); // ne doit jamais arriver, les méthode qui override celle-ci
//															// doivent appeller hasBeenInitialized() pour vérifier que
//															// l'objet n'a pas déjà été initialisé avant d'appeller
//															// celui-ci.
//		} else {
//			this.hasBeenInitialized = true;
//		}
//	}

//	protected class SpriteAlreadyInitializedException extends IllegalStateException {
//		private static final long serialVersionUID = -2352597748854686385L;
//
//		public SpriteAlreadyInitializedException() {
//			super("Sprite has already been initialized !");
//		}
//
//		public SpriteAlreadyInitializedException(String msg) {
//			super(msg);
//		}
//	}

}