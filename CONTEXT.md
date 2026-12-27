# Connect3D

A three-dimensional take on Connect 4, in which a person and the computer take turns dropping pieces onto pegs, each trying to complete a line of four.

## Language

### The board

**Board**:
The square base and its 16 pegs, arranged 4×4. It has 64 spaces.
_Avoid_: Grid, cube

**Peg**:
One of the 16 upright posts, holding up to four pieces stacked from the base up.
_Avoid_: Column, pole, stick

**Full peg**:
A peg that already holds four pieces and accepts no more.

**Space**:
A single position on the board that can hold one piece, identified by its peg and its layer.
_Avoid_: Cell, slot

**Layer**:
All 16 spaces at the same height above the base. There are four.
_Avoid_: Level, row, floor

### Playing

**Player**:
Either of the two sides in a game: the human or the computer.
_Avoid_: User, opponent

**Piece**:
A token belonging to one player, which stays in its space once dropped.
_Avoid_: Token, disc, bead, marble

**Drop**:
A player's whole turn: placing one piece on a peg that isn't full, where it comes to rest in the lowest empty space.
_Avoid_: Move, place

**Preview**:
The see-through piece showing the space where a drop on the highlighted peg would land.
_Avoid_: Ghost, shadow

**Difficulty**:
How well the computer chooses its drops. There are four, and a whole game is played at one of them. A match opens on Easy.
_Avoid_: Level

**Easy**:
The difficulty that picks at random among the pegs that aren't full.

**Medium**:
The difficulty that completes a line when it can, otherwise blocks the human's line, otherwise picks at random.

**Hard**:
The difficulty that plays like Medium, but also avoids drops that would let the human complete a line directly on top.

**Expert**:
The difficulty that chooses by looking several drops ahead.

### Ending a game

**Line**:
Four spaces in a row in any direction: straight, flat diagonal, climbing diagonal or cube diagonal. The board has 76.
_Avoid_: Row, connection

**Flat diagonal**:
A line running corner to corner within a single layer.

**Climbing diagonal**:
A line rising one layer per peg along a straight row of four pegs.

**Cube diagonal**:
A line rising one layer per peg along a diagonal row of four pegs, from a bottom corner of the board to the opposite top corner. There are four.
_Avoid_: Space diagonal

**Win**:
The end of a game in which a player's drop fills one or more lines with their own pieces.

**Draw**:
The end of a game in which all 64 spaces are filled and nobody has won.
_Avoid_: Tie

**Match**:
The games played from opening the window to closing it. The human starts the first game, and the starter alternates after each finished one.
_Avoid_: Session

**Tally**:
The count of the human's wins, the computer's wins and the draws at one difficulty in a match. Each difficulty has its own.
_Avoid_: Score

**Abandoned game**:
A game replaced by a new one before it ended, including by a change of difficulty. It isn't counted in the tally, and the same player starts again.
