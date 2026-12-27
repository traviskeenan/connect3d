package com.keenanfamily.connect3d.rules;

/** Plays sequences of drops written as each peg's x and z: "13" is the peg at x 1, z 3. */
final class Drops {

	/** Fills the board without completing a line. Found by a separate program, not by the code under test. */
	static final String DRAW = "13 02 00 11 23 12 01 33 31 01 33 23 33 02 13 00 31 13 30 30 21 11 30 33 23 00 13 22"
			+ " 12 12 31 20 01 01 23 31 00 20 21 30 32 03 11 21 21 20 02 10 32 02 10 32 03 12 20 22 32 11 03 10 03 10"
			+ " 22 22";

	private Drops() {
	}

	static void play(Game game, String pegs) {
		for (String peg : pegs.split(" ")) {
			game.drop(peg(peg));
		}
	}

	static Peg peg(String xz) {
		return new Peg(xz.charAt(0) - '0', xz.charAt(1) - '0');
	}
}
