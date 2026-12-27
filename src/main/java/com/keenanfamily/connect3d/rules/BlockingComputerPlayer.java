package com.keenanfamily.connect3d.rules;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/** Completes a line if it can, otherwise blocks the human's line, otherwise picks at random. */
class BlockingComputerPlayer implements ComputerPlayer {

	private final RandomGenerator random;

	BlockingComputerPlayer(RandomGenerator random) {
		this.random = random;
	}

	@Override
	public Peg choosePeg(Board board) {
		List<Peg> open = Peg.ALL.stream().filter(peg -> !board.isFull(peg)).toList();
		return pegCompletingLine(board, open, Player.COMPUTER)
				.or(() -> pegCompletingLine(board, open, Player.HUMAN))
				.orElseGet(() -> {
					List<Peg> candidates = candidates(board, open);
					return candidates.get(random.nextInt(candidates.size()));
				});
	}

	/** The pegs to pick from when there is no line to complete or block. */
	List<Peg> candidates(Board board, List<Peg> open) {
		return open;
	}

	private static Optional<Peg> pegCompletingLine(Board board, List<Peg> open, Player player) {
		return open.stream()
				.filter(peg -> board.wouldCompleteLine(board.landingSpace(peg).orElseThrow(), player))
				.findFirst();
	}
}
