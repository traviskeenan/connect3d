package com.keenanfamily.connect3d.rules;

import java.util.List;
import java.util.random.RandomGenerator;

/** Also avoids drops that would let the human complete a line directly on top, unless every open peg would. */
class CautiousComputerPlayer extends BlockingComputerPlayer {

	CautiousComputerPlayer(RandomGenerator random) {
		super(random);
	}

	@Override
	List<Peg> candidates(Board board, List<Peg> open) {
		List<Peg> safe = open.stream().filter(peg -> !setsUpHuman(board, peg)).toList();
		return safe.isEmpty() ? open : safe;
	}

	private static boolean setsUpHuman(Board board, Peg peg) {
		int above = board.landingSpace(peg).orElseThrow().layer() + 1;
		return above < Board.SIZE && board.wouldCompleteLine(new Space(peg, above), Player.HUMAN);
	}
}
