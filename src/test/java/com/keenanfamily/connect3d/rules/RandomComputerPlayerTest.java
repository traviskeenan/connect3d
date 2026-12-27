package com.keenanfamily.connect3d.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class RandomComputerPlayerTest {

	private final Game game = new Game(Player.HUMAN);
	private final ComputerPlayer computer = new RandomComputerPlayer(new Random(1));

	@Test
	void choosesAnyPegThatIsNotFull() {
		Peg full = new Peg(2, 1);
		for (int i = 0; i < 4; i++) {
			game.drop(full);
		}

		Set<Peg> chosen = new HashSet<>();
		for (int i = 0; i < 1_000; i++) {
			chosen.add(computer.choosePeg(game.board()));
		}

		Set<Peg> expected = new HashSet<>();
		for (int x = 0; x < 4; x++) {
			for (int z = 0; z < 4; z++) {
				expected.add(new Peg(x, z));
			}
		}
		expected.remove(full);
		assertEquals(expected, chosen);
	}
}
