package com.keenanfamily.connect3d.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class ExpertTest {

	/**
	 * The starter holds pegs 10 and 20 of one side of the lowest layer and 01 and 02 of another, so a
	 * drop on the corner they share would threaten both sides at once. The other player is to drop after
	 * these, or the starter after one more.
	 */
	private static final String STARTER_NEARLY_HAS_TWO_LINES = "10 10 20 23 01 31 02";

	private final ComputerPlayer expert = Difficulty.EXPERT.computerPlayer(new Random(1));

	@Test
	void completesALineRatherThanBlocking() {
		assertEquals(new Peg(1, 1), expert.choosePeg(after(Player.HUMAN, "00 11 00 11 00 11 22").board()));
	}

	@Test
	void blocksTheHumansLine() {
		assertEquals(new Peg(0, 0), expert.choosePeg(after(Player.HUMAN, "00 11 00 22 00").board()));
	}

	@Test
	void makesTwoThreatsAtOnceSoTheHumanCannotBlockBoth() {
		String drops = STARTER_NEARLY_HAS_TWO_LINES + " 10";
		Peg chosen = expert.choosePeg(after(Player.COMPUTER, drops).board());

		for (Peg reply : Peg.ALL) {
			Game game = after(Player.COMPUTER, drops);
			game.drop(chosen);
			if (!game.board().isFull(reply)) {
				game.drop(reply);
				game.drop(expert.choosePeg(game.board()));
				assertEquals(Optional.of(Player.COMPUTER), game.winner(), "after the human drops on " + reply);
			}
		}
	}

	@Test
	void stopsTheHumanMakingTwoThreatsAtOnce() {
		Peg chosen = expert.choosePeg(after(Player.HUMAN, STARTER_NEARLY_HAS_TWO_LINES).board());

		for (Peg first : Peg.ALL) {
			Game game = after(Player.HUMAN, STARTER_NEARLY_HAS_TWO_LINES);
			game.drop(chosen);
			game.drop(first);
			Peg reply = expert.choosePeg(game.board());
			for (Peg second : Peg.ALL) {
				Game next = after(Player.HUMAN, STARTER_NEARLY_HAS_TWO_LINES);
				List.of(chosen, first, reply).forEach(next::drop);
				if (!next.isOver() && !next.board().isFull(second)) {
					next.drop(second);
					assertNotEquals(Optional.of(Player.HUMAN), next.winner(), "after " + first + " and " + second);
				}
			}
		}
	}

	@Test
	void variesItsPlayAmongEquallyGoodDrops() {
		Board empty = new Game(Player.COMPUTER).board();
		Set<Peg> chosen = new HashSet<>();
		for (int i = 0; i < 6; i++) {
			chosen.add(expert.choosePeg(empty));
		}

		assertTrue(chosen.size() > 1, "always chose " + chosen);
	}

	@Test
	void playsOnUntilTheBoardIsFull() {
		String[] drops = Drops.DRAW.split(" ");
		Game game = after(Player.COMPUTER, String.join(" ", List.of(drops).subList(0, 56)));
		while (!game.isOver()) {
			game.drop(expert.choosePeg(game.board()));
		}
	}

	private static Game after(Player starter, String drops) {
		Game game = new Game(starter);
		Drops.play(game, drops);
		return game;
	}
}
