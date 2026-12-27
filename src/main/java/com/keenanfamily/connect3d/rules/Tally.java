package com.keenanfamily.connect3d.rules;

/** How the finished games of a match ended. */
public record Tally(int humanWins, int computerWins, int draws) {

	Tally plus(Game finished) {
		return finished.winner()
				.map(winner -> winner == Player.HUMAN
						? new Tally(humanWins + 1, computerWins, draws)
						: new Tally(humanWins, computerWins + 1, draws))
				.orElseGet(() -> new Tally(humanWins, computerWins, draws + 1));
	}
}
