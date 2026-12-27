package com.keenanfamily.connect3d.rules;

import java.util.random.RandomGenerator;

/** How well the computer chooses its drops, from the simplest to the strongest. */
public enum Difficulty {
	EASY, MEDIUM, HARD, EXPERT;

	/** The computer player for this difficulty. It uses {@code random} to pick among drops it likes equally. */
	public ComputerPlayer computerPlayer(RandomGenerator random) {
		return switch (this) {
			case EASY -> new RandomComputerPlayer(random);
			case MEDIUM -> new BlockingComputerPlayer(random);
			case HARD -> new CautiousComputerPlayer(random);
			case EXPERT -> new LookAheadComputerPlayer(random);
		};
	}
}
