package com.keenanfamily.connect3d.rules;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The pegs and the pieces on them. Only a {@link Game} can add pieces. */
public class Board {

	/** Pegs along each side of the base, layers, and spaces in a line. */
	public static final int SIZE = 4;

	private final Map<Space, Player> pieces = new HashMap<>();

	/** A separate board with the same pieces, which later drops don't change. */
	public Board copy() {
		Board copy = new Board();
		copy.pieces.putAll(pieces);
		return copy;
	}

	static boolean inRange(int coordinate) {
		return coordinate >= 0 && coordinate < SIZE;
	}

	public Optional<Player> pieceAt(Space space) {
		return Optional.ofNullable(pieces.get(space));
	}

	/** Where a piece dropped on this peg would come to rest, or empty if the peg is full. */
	public Optional<Space> landingSpace(Peg peg) {
		for (int layer = 0; layer < SIZE; layer++) {
			Space space = new Space(peg, layer);
			if (!pieces.containsKey(space)) {
				return Optional.of(space);
			}
		}
		return Optional.empty();
	}

	/** The pegs that aren't full. */
	List<Peg> openPegs() {
		return Peg.ALL.stream().filter(peg -> !isFull(peg)).toList();
	}

	public boolean isFull(Peg peg) {
		return landingSpace(peg).isEmpty();
	}

	/** Whether this player's piece in this empty space would complete a line. */
	boolean wouldCompleteLine(Space space, Player player) {
		return Line.ALL.stream()
				.filter(line -> line.spaces().contains(space))
				.anyMatch(line -> line.spaces().stream()
						.allMatch(other -> other.equals(space) || pieces.get(other) == player));
	}

	void put(Space space, Player player) {
		pieces.put(space, player);
	}
}
