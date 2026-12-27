package com.keenanfamily.connect3d.rules;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** The pegs and the pieces on them. Only a {@link Game} can add pieces. */
public class Board {

	/** Pegs along each side of the base, layers, and spaces in a line. */
	public static final int SIZE = 4;

	private final Map<Space, Player> pieces = new HashMap<>();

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

	public boolean isFull(Peg peg) {
		return landingSpace(peg).isEmpty();
	}

	void put(Space space, Player player) {
		pieces.put(space, player);
	}
}
