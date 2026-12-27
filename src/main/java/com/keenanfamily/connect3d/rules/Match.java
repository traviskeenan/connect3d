package com.keenanfamily.connect3d.rules;

/** The games played since the window was opened. */
public class Match {

	private Player starter = Player.HUMAN;
	private Game game = new Game(starter);
	private Tally earlierGames = new Tally(0, 0, 0);

	public Game game() {
		return game;
	}

	/** Includes the current game once it is over. */
	public Tally tally() {
		return game.isOver() ? earlierGames.plus(game) : earlierGames;
	}

	/** Starts afresh. An unfinished game is abandoned: it isn't counted, and its starter starts again. */
	public void newGame() {
		if (game.isOver()) {
			earlierGames = tally();
			starter = starter.other();
		}
		game = new Game(starter);
	}
}
