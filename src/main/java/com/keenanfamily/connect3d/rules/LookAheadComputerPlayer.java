package com.keenanfamily.connect3d.rules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * Tries every sequence of drops up to a fixed number ahead, assuming the human always replies with
 * their best drop, and picks at random among the drops that turn out best.
 *
 * <p>For speed, each player's pieces are the bits of a {@code long}, one bit per space. This is a
 * negamax search with alpha-beta pruning: every score is from the point of view of the player about to
 * drop, and sequences that can't change the choice are skipped.
 */
class LookAheadComputerPlayer implements ComputerPlayer {

	/**
	 * How far ahead to look. Fixed, rather than as far as time allows, so that Expert is equally strong
	 * on every computer. Each extra drop takes several times longer:
	 * on the computer it was tuned on, looking 7 ahead took up to 0.7 seconds and 8 up to 4.5.
	 */
	private static final int DROPS_AHEAD = 7;

	/** More than any unfinished position can score. */
	private static final int WIN = 1_000_000;
	/** More than any score at all. */
	private static final int INFINITY = 2 * WIN;
	/** What a line is worth to a player who holds this many of its spaces while the other holds none. */
	private static final int[] LINE_SCORES = { 0, 1, 5, 25 };

	private static final long LOWEST_LAYER = bits(Peg.ALL.stream().map(peg -> new Space(peg, 0)));
	private static final long[] LINES = Line.ALL.stream().mapToLong(line -> bits(line.spaces().stream())).toArray();
	/** For each space's bit number, the lines through it. */
	private static final long[][] LINES_THROUGH = linesThrough();
	/** Pegs with the most lines first, since trying good drops early lets the search skip more. */
	private static final List<Peg> PEGS = Peg.ALL.stream()
			.sorted(Comparator.comparingInt(peg -> -LINES_THROUGH[bitNumber(new Space(peg, 0))].length))
			.toList();
	/** For each peg in the same order, the bits of its spaces. */
	private static final long[] PEG_SPACES = PEGS.stream().mapToLong(peg -> bits(spaces(peg))).toArray();

	private final RandomGenerator random;

	LookAheadComputerPlayer(RandomGenerator random) {
		this.random = random;
	}

	@Override
	public Peg choosePeg(Board board) {
		long computer = pieces(board, Player.COMPUTER);
		long human = pieces(board, Player.HUMAN);
		long open = openSpaces(computer, human);
		long completing = completing(computer, open);
		long candidates = completing != 0 ? completing : blockingOrAny(human, open);

		List<Peg> best = new ArrayList<>();
		int bestScore = -INFINITY;
		for (int i = 0; i < PEG_SPACES.length; i++) {
			long drop = candidates & PEG_SPACES[i];
			if (drop == 0) {
				continue;
			}
			// One below the best score, so that a drop that only equals it still gets its exact score
			int score = completing != 0
					? WIN
					: -score(human, computer | drop, DROPS_AHEAD - 1, -INFINITY, -(bestScore - 1));
			if (score > bestScore) {
				bestScore = score;
				best.clear();
			}
			if (score == bestScore) {
				best.add(PEGS.get(i));
			}
		}
		return best.get(random.nextInt(best.size()));
	}

	/**
	 * How good the position is for the player about to drop, who holds the pieces in {@code own}. Exact
	 * if it is between {@code alpha} and {@code beta}; otherwise only known to be outside them.
	 */
	private static int score(long own, long other, int dropsLeft, int alpha, int beta) {
		long open = openSpaces(own, other);
		if (open == 0) {
			return 0;
		}
		if (completing(own, open) != 0) {
			// The more drops left, the sooner the win
			return WIN + dropsLeft;
		}
		if (dropsLeft == 0) {
			return estimate(own, other);
		}
		long candidates = blockingOrAny(other, open);
		int best = -INFINITY;
		for (long pegSpaces : PEG_SPACES) {
			long drop = candidates & pegSpaces;
			if (drop != 0) {
				best = Math.max(best, -score(other, own | drop, dropsLeft - 1, -beta, -Math.max(alpha, best)));
				if (best >= beta) {
					break;
				}
			}
		}
		return best;
	}

	/** The spaces where a piece could land. */
	private static long openSpaces(long own, long other) {
		long taken = own | other;
		// Shifting by a layer gives the spaces on top of pieces; the lowest layer needs nothing beneath it
		return (taken << Peg.ALL.size() | LOWEST_LAYER) & ~taken;
	}

	/** The open spaces where the player holding {@code pieces} would complete a line. */
	private static long completing(long pieces, long open) {
		long completing = 0;
		for (long rest = open; rest != 0; rest &= rest - 1) {
			long space = Long.lowestOneBit(rest);
			for (long line : LINES_THROUGH[Long.numberOfTrailingZeros(space)]) {
				if (((pieces | space) & line) == line) {
					completing |= space;
					break;
				}
			}
		}
		return completing;
	}

	/** The open spaces that block a line, or if there are none to block, all of them. */
	private static long blockingOrAny(long other, long open) {
		long blocking = completing(other, open);
		return blocking != 0 ? blocking : open;
	}

	/** Compares the lines each player could still complete. */
	private static int estimate(long own, long other) {
		int score = 0;
		for (long line : LINES) {
			int ownPieces = Long.bitCount(own & line);
			int otherPieces = Long.bitCount(other & line);
			if (otherPieces == 0) {
				score += LINE_SCORES[ownPieces];
			} else if (ownPieces == 0) {
				score -= LINE_SCORES[otherPieces];
			}
		}
		return score;
	}

	private static long pieces(Board board, Player player) {
		return bits(allSpaces().filter(space -> board.pieceAt(space).equals(Optional.of(player))));
	}

	private static Stream<Space> allSpaces() {
		return Peg.ALL.stream().flatMap(LookAheadComputerPlayer::spaces);
	}

	private static Stream<Space> spaces(Peg peg) {
		return IntStream.range(0, Board.SIZE).mapToObj(layer -> new Space(peg, layer));
	}

	private static long bits(Stream<Space> spaces) {
		return spaces.mapToLong(space -> 1L << bitNumber(space)).reduce(0, (a, b) -> a | b);
	}

	/** Counts along the lowest layer first, then the one above, and so on. */
	private static int bitNumber(Space space) {
		return space.layer() * Peg.ALL.size() + Peg.ALL.indexOf(space.peg());
	}

	private static long[][] linesThrough() {
		return IntStream.range(0, Long.SIZE)
				.mapToObj(bit -> LongStream.of(LINES).filter(line -> (line >> bit & 1) == 1).toArray())
				.toArray(long[][]::new);
	}
}
