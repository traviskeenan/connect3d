package com.keenanfamily.connect3d.rules;

import java.util.List;
import java.util.random.RandomGenerator;

/** The simplest difficulty: any peg that isn't full, each equally likely. */
public class RandomComputerPlayer implements ComputerPlayer {

	private final RandomGenerator random;

	public RandomComputerPlayer(RandomGenerator random) {
		this.random = random;
	}

	@Override
	public Peg choosePeg(Board board) {
		List<Peg> open = Peg.ALL.stream().filter(peg -> !board.isFull(peg)).toList();
		return open.get(random.nextInt(open.size()));
	}
}
