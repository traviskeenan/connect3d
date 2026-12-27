# Add a smarter difficulty

Status: needs-triage

The computer drops at random, so it is easy to beat. Add a harder difficulty and a way to choose between them.

Suggested behaviour, not yet agreed: complete a line when it can, otherwise block the human's line, otherwise pick at random.

## To decide

- How the human chooses a difficulty. The game opens straight onto a board and has no menu.
- Whether changing difficulty partway through abandons the current game.
- Whether the tally is kept separately for each difficulty.
- Whether to plan for more than two difficulties now.

## Pointers

- A difficulty is an implementation of `ComputerPlayer` in the `rules` package, passed to `GameController` in `Application`.
