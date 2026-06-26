package game.gradius.entity;

import java.util.LinkedList;

import engine.entity.Entity;
import engine.gal.GALBot;
import engine.gal.aut.AST2Aut;
import engine.gal.aut.Automaton;
import engine.geometry.Grid;
import engine.geometry.ISU;
import engine.graphics.avatars.Avatar;
import engine.move.Model;
import gal.ast.AST;
import gal.parser.Parser;
import game.Game;
import game.gradius.graphics.DragonBodyAvatar;
import game.gradius.graphics.DragonHeadAvatar;
import game.gradius.stunt.FollowerStunt;
import game.gradius.stunt.FollowerStunt.MovementState;
import game.gradius.stunt.LeaderStunt;

public class Dragon extends Entity {
	
	private DragonPart[] dragon_parts;
	private int dragon_parts_index;
	private final static int TICK_DELAY;
	private static final Game game;
	private final static Model model;

	static {
		TICK_DELAY = 8;
		game = Game.game();
		model=game.model;
	}
	
	private Automaton loadAutomaton(String galFilePath, String automatonName) {
		try {
			AST ast = Parser.from_file(galFilePath);
			AST2Aut converter = new AST2Aut(ast);

			for (Automaton automaton : converter.getAutomata()) {
				if (automaton.name().equals(automatonName)) {
					return automaton;
				}
			}

			throw new IllegalArgumentException("Automaton not found: " + automatonName);

		} catch (Exception e) {
			throw new RuntimeException("Cannot load GAL automaton from: " + galFilePath, e);
		}
	}

	public Dragon(int nb_segments) {
		super("Dragon");
		dragon_parts_index=0;
		dragon_parts = new DragonPart[nb_segments+1];
		DragonHead head = new DragonHead();
		model.add(head);
		GALBot dragonBot = new GALBot(head);
		head.bot(dragonBot);
		dragon_parts[dragon_parts_index++]=head;
		
		LeaderStunt headStunt = new LeaderStunt(model, head);
		model.add(head, headStunt);
		headStunt.setMaxLinearSpeed(40);
		headStunt.setMaxAngularSpeed(45);
		
		Automaton dragonAutomaton = loadAutomaton("src/engine/gal/passiveDragon.gal", "PassiveDragon");
		dragonBot.set(dragonAutomaton);
		
		DragonHeadAvatar headAvatar = new DragonHeadAvatar(head);
		headAvatar.set_z_order(Avatar.MAX_ZORDER-1);
		LinkedList<MovementState> leaderHistory = headStunt.getHistory();
		for(int i=0; i<nb_segments; i++) {
			DragonBody body = new DragonBody();
			FollowerStunt bodyStunt = new FollowerStunt(model, body, leaderHistory, TICK_DELAY);
			model.add(body, bodyStunt);
			DragonBodyAvatar bodyAvatar = new DragonBodyAvatar(body);
			bodyAvatar.set_z_order(Avatar.MAX_ZORDER-i-2);
			dragon_parts[dragon_parts_index++]=body;
			leaderHistory = bodyStunt.getMyHistory();
		}
		place(isu.new Coord(0,0));
	}
	
	public DragonPart getHead() {
		return dragon_parts[0];
	}
	
	@Override
	public void place(ISU.Coord center) {
		super.place(center); 
		
		for(Entity part: dragon_parts) {
			part.place(center);
		}
	}
	
	@Override
	public void place(Grid.Position pos) {
		super.place(pos); 
		
		for(Entity part: dragon_parts) {
			part.place(pos);
		}
	}

	@Override
	protected void setBounding() {
		clearBounding();
	}

}