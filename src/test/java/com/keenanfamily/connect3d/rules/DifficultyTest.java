package com.keenanfamily.connect3d.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class DifficultyTest {

	private static final Set<Peg> ALL_PEGS = Set.copyOf(Peg.ALL);

	/** The human holds the second layer of pegs 00, 10 and 20, and peg 30 is empty. */
	private static final String HUMAN_NEEDS_SECOND_LAYER_OF_30 = "20 00 00 10 10 33 20";

	private final Random random = new Random(1);

	@Test
	void easyPicksAnyOpenPegEvenWhenItCouldWin() {
		assertEquals(ALL_PEGS, choices(Difficulty.EASY, "00 11 00 11 22 11 33"));
	}

	@Test
	void mediumCompletesALineRatherThanBlocking() {
		assertEquals(pegs("11"), choices(Difficulty.MEDIUM, "00 11 00 11 00 11 22"));
	}

	@Test
	void mediumBlocksTheHumansLine() {
		assertEquals(pegs("00"), choices(Difficulty.MEDIUM, "00 11 00 22 00"));
	}

	@Test
	void mediumOtherwisePicksAnyOpenPeg() {
		assertEquals(ALL_PEGS, choices(Difficulty.MEDIUM, "00"));
	}

	@Test
	void mediumCanSetUpTheHumansLine() {
		assertEquals(ALL_PEGS, choices(Difficulty.MEDIUM, HUMAN_NEEDS_SECOND_LAYER_OF_30));
	}

	@Test
	void hardCompletesALineRatherThanBlocking() {
		assertEquals(pegs("11"), choices(Difficulty.HARD, "00 11 00 11 00 11 22"));
	}

	@Test
	void hardAvoidsSettingUpTheHumansLine() {
		Set<Peg> expected = new HashSet<>(ALL_PEGS);
		expected.remove(new Peg(3, 0));

		assertEquals(expected, choices(Difficulty.HARD, HUMAN_NEEDS_SECOND_LAYER_OF_30));
	}

	/** Found by a separate program: the human threatens a line on peg 22, and another in the space above. */
	@Test
	void hardBlocksEvenIfThatSetsUpAnotherLine() {
		assertEquals(pegs("22"), choices(Difficulty.HARD, "32 21 02 10 32 32 03 23 32 01 02 30 22 12 12"));
	}

	/** Found by a separate program: a drop on any of the four open pegs sets up the human's line. */
	@Test
	void hardPicksAnyOpenPegWhenEveryOneSetsUpTheHumansLine() {
		assertEquals(pegs("10 02 22 23"), choices(Difficulty.HARD,
				"02 33 01 31 32 12 00 03 13 32 11 31 01 00 03 21 30 22 01 01 13 20 23 32 31 33 30 20 33 33 21 12 10 32"
						+ " 11 30 13 13 03 20 20 31 30 12 12 21 21 03 11 11 00 10 00"));
	}

	/** Every peg the computer picks in many tries, after the human and then the computer take turns making these drops. */
	private Set<Peg> choices(Difficulty difficulty, String drops) {
		Game game = new Game(Player.HUMAN);
		Drops.play(game, drops);
		assertEquals(Player.COMPUTER, game.turn());
		ComputerPlayer computer = difficulty.computerPlayer(random);
		Set<Peg> chosen = new HashSet<>();
		for (int i = 0; i < 500; i++) {
			chosen.add(computer.choosePeg(game.board()));
		}
		return chosen;
	}

	private static Set<Peg> pegs(String pegs) {
		Set<Peg> set = new HashSet<>();
		for (String peg : pegs.split(" ")) {
			set.add(Drops.peg(peg));
		}
		return set;
	}
}
