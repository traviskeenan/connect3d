package com.keenanfamily.connect3d.rules;

/** Chooses the computer's drops. Each difficulty is one implementation. */
public interface ComputerPlayer {

	/** Returns a peg that isn't full. The board must have one. */
	Peg choosePeg(Board board);
}
