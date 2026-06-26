package game.gradius.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import engine.entity.Entity;
import engine.gal.arguments.Category;
import engine.geometry.Grid;
import engine.geometry.ISU;
import engine.geometry.Grid.Position;
import engine.geometry.ISU.Dimension;
import engine.shape.Rect;
import game.Game;

public class Boss extends Entity {
	private double size;
	private double cell;
	private double fsize = 40;

	private final List<Mandibule> mandibules = new ArrayList<>();
	public Boss() {
		super("Boss");
		cell = Game.game().cmPerCell;

		setSize(isu.new Dimension(fsize * cell, 30.0 * cell));
		setStep(isu.new Dimension(cell, cell));
		category(Category.Adversary);

		place(grid.new Position(5, grid.height() / 2));
	}

	@Override
	protected void setBounding() {
		clearBounding();
		size+=2;
		if(size>=fsize) {
			size =fsize;
		}
		setSize(isu.new Dimension(fsize * cell, 30.0 * cell));
		addBounding(new Rect(center(), size(), orientation()));
		
	}
	public void attachMandibule(Mandibule mandibule) {
		if( mandibule ==null) {
			throw new IllegalArgumentException("mandibule cannot be null");
		}
		if(!mandibules.contains(mandibule)) {
			mandibules.add(mandibule);
			mandibule.attachTo(this);
			mandibule.placeRelativeTo(this);
		}
	}
	public List<Mandibule> mandibules(){
		return Collections.unmodifiableList(mandibules);
	}
	
	private void syncMandibules() {
		for(Mandibule m : mandibules) {
			if(!m.dead()) {
				m.placeRelativeTo(this);
			}
		}
	}
	
	// LIFE
	@Override
	public void kill() {
		if (dead()) {
			return;
		}

		super.kill();

		for (Mandibule m : mandibules) {
			if (!m.dead()) {
				m.kill();
			}
		}
	}
	
	// MOVEMENT

		@Override
		public void place(Grid.Position position) {
			super.place(position);
			syncMandibules();
		}

		@Override
		public void place(ISU.Coord center) {
			super.place(center);
			syncMandibules();
		}

		@Override
		public void translate(ISU.Vector v) {
			super.translate(v);
			syncMandibules();
		}

		@Override
		public void translate(Grid.Vector v) {
			super.translate(v);
			syncMandibules();
		}


}
