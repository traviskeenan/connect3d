package com.keenanfamily.connect3d.rules;

import java.util.EnumMap;
import java.util.Map;

/** The games played since the window was opened. */
public class Match {

	private Player starter = Player.HUMAN;
	private Game game = new Game(starter);
	private Difficulty difficulty = Difficulty.EASY;
	private final Map<Difficulty, Tally> earlierGames = new EnumMap<>(Difficulty.class);

	public Game game() {
		return game;
	}

	public Difficulty difficulty() {
		return difficulty;
	}

	/** The tally at the current difficulty. Includes the current game once it is over. */
	public Tally tally() {
		Tally earlier = earlierGames.getOrDefault(difficulty, new Tally(0, 0, 0));
		return game.isOver() ? earlier.plus(game) : earlier;
	}

	/** Starts afresh. An unfinished game is abandoned: it isn't counted, and its starter starts again. */
	public void newGame() {
		if (game.isOver()) {
			earlierGames.put(difficulty, tally());
			starter = starter.other();
		}
		game = new Game(starter);
	}

	/** Starts a new game at another difficulty. Does nothing if it is already the current one. */
	public void changeDifficulty(Difficulty chosen) {
		if (chosen == difficulty) {
			return;
		}
		newGame();
		difficulty = chosen;
	}
}
