package com.keenanfamily.connect3d.rules;

/** A position on the board. Layer 0 rests on the base and layer 3 is the top. */
public record Space(Peg peg, int layer) {

	public Space {
		if (!Board.inRange(layer)) {
			throw new IllegalArgumentException("No layer " + layer);
		}
	}
}
