package com.keenanfamily.connect3d.rules;

import java.util.ArrayList;
import java.util.List;

/** Four spaces in a row, in any direction. */
public record Line(List<Space> spaces) {

	static final List<Line> ALL = findAll();

	public Line {
		spaces = List.copyOf(spaces);
	}

	private static List<Line> findAll() {
		List<Line> lines = new ArrayList<>();
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				for (int dz = -1; dz <= 1; dz++) {
					// Of each direction and its opposite, keep one, so no line is found twice
					if (dx * 9 + dy * 3 + dz > 0) {
						addLinesInDirection(dx, dy, dz, lines);
					}
				}
			}
		}
		return List.copyOf(lines);
	}

	private static void addLinesInDirection(int dx, int dy, int dz, List<Line> lines) {
		int last = Board.SIZE - 1;
		for (int x = 0; x < Board.SIZE; x++) {
			for (int y = 0; y < Board.SIZE; y++) {
				for (int z = 0; z < Board.SIZE; z++) {
					if (Board.inRange(x + last * dx) && Board.inRange(y + last * dy) && Board.inRange(z + last * dz)) {
						List<Space> spaces = new ArrayList<>();
						for (int i = 0; i < Board.SIZE; i++) {
							spaces.add(new Space(new Peg(x + i * dx, z + i * dz), y + i * dy));
						}
						lines.add(new Line(spaces));
					}
				}
			}
		}
	}
}
