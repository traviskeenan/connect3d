package com.keenanfamily.connect3d.rules;

import java.util.List;
import java.util.Optional;

/** One game, from an empty board to a win or a draw. */
public class Game {

	private final Board board = new Board();
	private Player turn;
	private int drops;
	private Player winner;
	private List<Line> winningLines = List.of();

	public Game(Player starter) {
		this.turn = starter;
	}

	public Board board() {
		return board;
	}

	public Player turn() {
		return turn;
	}

	public boolean isOver() {
		return winner != null || drops == Board.SIZE * Board.SIZE * Board.SIZE;
	}

	/** The winner, or empty if the game is a draw or still going. */
	public Optional<Player> winner() {
		return Optional.ofNullable(winner);
	}

	/** Every line the winning drop completed; empty if nobody has won. */
	public List<Line> winningLines() {
		return winningLines;
	}

	/**
	 * Drops a piece for the player whose turn it is.
	 *
	 * @return the space where the piece came to rest
	 * @throws IllegalStateException if the peg is full or the game is over
	 */
	public Space drop(Peg peg) {
		if (isOver()) {
			throw new IllegalStateException("The game is over");
		}
		Space space = board.landingSpace(peg)
				.orElseThrow(() -> new IllegalStateException(peg + " is full"));
		board.put(space, turn);
		drops++;
		winningLines = Line.ALL.stream()
				.filter(line -> line.spaces().contains(space))
				.filter(line -> line.spaces().stream().allMatch(s -> board.pieceAt(s).equals(Optional.of(turn))))
				.toList();
		if (!winningLines.isEmpty()) {
			winner = turn;
		}
		turn = turn.other();
		return space;
	}
}
