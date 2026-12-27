package com.keenanfamily.connect3d.rules;

import java.util.List;
import java.util.stream.IntStream;

/** A peg, identified by its position on the base: {@code x} and {@code z} each run from 0 to 3. */
public record Peg(int x, int z) {

	/** All 16 pegs. */
	public static final List<Peg> ALL = IntStream.range(0, Board.SIZE * Board.SIZE)
			.mapToObj(i -> new Peg(i % Board.SIZE, i / Board.SIZE))
			.toList();

	public Peg {
		if (!Board.inRange(x) || !Board.inRange(z)) {
			throw new IllegalArgumentException("No peg at " + x + ", " + z);
		}
	}
}
