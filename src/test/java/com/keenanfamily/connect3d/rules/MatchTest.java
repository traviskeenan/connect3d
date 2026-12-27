package com.keenanfamily.connect3d.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MatchTest {

	private final Match match = new Match();

	@Test
	void theHumanStartsTheFirstGameThenTheStarterAlternates() {
		assertEquals(Player.HUMAN, match.game().turn());

		starterWins();
		match.newGame();
		assertEquals(Player.COMPUTER, match.game().turn());

		starterWins();
		match.newGame();
		assertEquals(Player.HUMAN, match.game().turn());
	}

	@Test
	void theTallyCountsAWinAsSoonAsItHappensAndKeepsItAfterwards() {
		assertEquals(new Tally(0, 0, 0), match.tally());

		starterWins();
		assertEquals(new Tally(1, 0, 0), match.tally());

		match.newGame();
		assertEquals(new Tally(1, 0, 0), match.tally());

		starterWins();
		assertEquals(new Tally(1, 1, 0), match.tally());
	}

	@Test
	void theTallyCountsDraws() {
		String draw = "13 02 00 11 23 12 01 33 31 01 33 23 33 02 13 00 31 13 30 30 21 11 30 33 23 00 13 22 12 12 31 20"
				+ " 01 01 23 31 00 20 21 30 32 03 11 21 21 20 02 10 32 02 10 32 03 12 20 22 32 11 03 10 03 10 22 22";
		for (String peg : draw.split(" ")) {
			match.game().drop(new Peg(peg.charAt(0) - '0', peg.charAt(1) - '0'));
		}

		assertEquals(new Tally(0, 0, 1), match.tally());
	}

	@Test
	void anAbandonedGameIsNotCountedAndItsStarterStartsAgain() {
		match.game().drop(new Peg(0, 0));

		match.newGame();

		assertEquals(new Tally(0, 0, 0), match.tally());
		assertEquals(Player.HUMAN, match.game().turn());
		assertTrue(match.game().board().pieceAt(new Space(new Peg(0, 0), 0)).isEmpty());
	}

	private void starterWins() {
		for (int i = 0; i < 3; i++) {
			match.game().drop(new Peg(0, 0));
			match.game().drop(new Peg(1, 1));
		}
		match.game().drop(new Peg(0, 0));
	}
}
