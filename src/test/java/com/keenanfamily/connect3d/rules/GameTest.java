package com.keenanfamily.connect3d.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class GameTest {

	private final Game game = new Game(Player.HUMAN);

	@Test
	void aPieceFallsToTheBaseOrOntoTheLastPiece() {
		Peg peg = new Peg(1, 2);

		assertEquals(new Space(peg, 0), game.drop(peg));
		assertEquals(new Space(peg, 1), game.drop(peg));

		assertEquals(Optional.of(Player.HUMAN), game.board().pieceAt(new Space(peg, 0)));
		assertEquals(Optional.of(Player.COMPUTER), game.board().pieceAt(new Space(peg, 1)));
		assertEquals(Optional.empty(), game.board().pieceAt(new Space(peg, 2)));
	}

	@Test
	void aFullPegAcceptsNoMoreAndKeepsTheTurn() {
		Peg peg = new Peg(0, 0);
		for (int i = 0; i < 4; i++) {
			game.drop(peg);
		}

		assertTrue(game.board().isFull(peg));
		assertThrows(IllegalStateException.class, () -> game.drop(peg));
		assertEquals(Player.HUMAN, game.turn());
	}

	@Test
	void aVerticalLineWinsAndEndsTheGame() {
		Drops.play(game, "00 11 00 11 00 11");
		assertFalse(game.isOver());

		Drops.play(game, "00");

		assertTrue(game.isOver());
		assertEquals(Optional.of(Player.HUMAN), game.winner());
		assertEquals(List.of(line("00:0 00:1 00:2 00:3")), game.winningLines());
		assertThrows(IllegalStateException.class, () -> Drops.play(game, "22"));
	}

	@Test
	void theComputerCanWin() {
		Drops.play(game, "33 00 33 01 33 02 11 03");

		assertEquals(Optional.of(Player.COMPUTER), game.winner());
	}

	@Test
	void oneDropCanCompleteTwoLines() {
		Drops.play(game, "00 00 10 10 20 20 31 31 32 32 33 33 30");

		assertEquals(
				Set.of(line("00:0 10:0 20:0 30:0"), line("30:0 31:0 32:0 33:0")),
				Set.copyOf(game.winningLines()));
	}

	@Test
	void aFullBoardWithNoLineIsADraw() {
		Drops.play(game, Drops.DRAW);

		assertTrue(game.isOver());
		assertEquals(Optional.empty(), game.winner());
		assertEquals(List.of(), game.winningLines());
	}

	/**
	 * Exactly 76 sets of four spaces are evenly spaced in a straight line. If random games are won by
	 * 76 different lines, and each is such a set, then every line is recognised and nothing else is.
	 */
	@Test
	void everyOneOfThe76LinesWins() {
		Random random = new Random(1);
		Set<Line> seen = new HashSet<>();

		for (int i = 0; i < 20_000; i++) {
			Game randomGame = new Game(Player.HUMAN);
			while (!randomGame.isOver()) {
				Peg peg = new Peg(random.nextInt(4), random.nextInt(4));
				if (!randomGame.board().isFull(peg)) {
					randomGame.drop(peg);
				}
			}
			for (Line line : randomGame.winningLines()) {
				assertStraightAndEvenlySpaced(line);
				for (Space space : line.spaces()) {
					assertEquals(randomGame.winner(), randomGame.board().pieceAt(space));
				}
				seen.add(line);
			}
		}

		assertEquals(76, seen.size());
	}

	private static void assertStraightAndEvenlySpaced(Line line) {
		List<Space> spaces = line.spaces();
		assertEquals(4, Set.copyOf(spaces).size());
		for (int i = 2; i < 4; i++) {
			assertEquals(step(spaces.get(0), spaces.get(1)), step(spaces.get(i - 1), spaces.get(i)));
		}
	}

	private static List<Integer> step(Space from, Space to) {
		return List.of(to.peg().x() - from.peg().x(), to.layer() - from.layer(), to.peg().z() - from.peg().z());
	}

	/** A line written as "xz:layer" for each space. */
	private static Line line(String spaces) {
		return new Line(Stream.of(spaces.split(" "))
				.map(space -> new Space(Drops.peg(space), space.charAt(3) - '0'))
				.toList());
	}
}
