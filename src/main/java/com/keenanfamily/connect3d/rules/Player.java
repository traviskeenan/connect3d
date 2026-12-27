package com.keenanfamily.connect3d.rules;

public enum Player {
	HUMAN, COMPUTER;

	public Player other() {
		return this == HUMAN ? COMPUTER : HUMAN;
	}
}
