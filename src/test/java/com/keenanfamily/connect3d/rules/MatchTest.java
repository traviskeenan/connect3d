package com.keenanfamily.connect3d.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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
		Drops.play(match.game(), Drops.DRAW);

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

	@Test
	void aMatchOpensOnEasy() {
		assertEquals(Difficulty.EASY, match.difficulty());
	}

	@Test
	void eachDifficultyKeepsItsOwnTally() {
		starterWins();

		match.changeDifficulty(Difficulty.HARD);
		assertEquals(Difficulty.HARD, match.difficulty());
		assertEquals(new Tally(0, 0, 0), match.tally());

		starterWins();
		assertEquals(new Tally(0, 1, 0), match.tally());

		match.changeDifficulty(Difficulty.EASY);
		assertEquals(new Tally(1, 0, 0), match.tally());

		match.changeDifficulty(Difficulty.HARD);
		assertEquals(new Tally(0, 1, 0), match.tally());
	}

	@Test
	void theStarterAlternatesAcrossDifficulties() {
		starterWins();

		match.changeDifficulty(Difficulty.MEDIUM);

		assertEquals(Player.COMPUTER, match.game().turn());
	}

	@Test
	void changingDifficultyAbandonsAnUnfinishedGame() {
		match.game().drop(new Peg(0, 0));

		match.changeDifficulty(Difficulty.EXPERT);

		assertEquals(Player.HUMAN, match.game().turn());
		assertTrue(match.game().board().pieceAt(new Space(new Peg(0, 0), 0)).isEmpty());
		match.changeDifficulty(Difficulty.EASY);
		assertEquals(new Tally(0, 0, 0), match.tally());
	}

	@Test
	void choosingTheCurrentDifficultyKeepsTheGame() {
		Game game = match.game();

		match.changeDifficulty(Difficulty.EASY);

		assertSame(game, match.game());
	}

	private void starterWins() {
		for (int i = 0; i < 3; i++) {
			match.game().drop(new Peg(0, 0));
			match.game().drop(new Peg(1, 1));
		}
		match.game().drop(new Peg(0, 0));
	}
}
