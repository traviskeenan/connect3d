# Add smarter difficulties

Status: resolved

The computer drops at random, so it is easy to beat. Add three harder difficulties and a way to choose between all four. Terms are defined in `CONTEXT.md`.

## Difficulties

- **Easy**: picks at random among the pegs that aren't full, as today.
- **Medium**: completes a line if it can, otherwise blocks the human's line, otherwise picks at random.
- **Hard**: completes a line if it can, otherwise blocks, otherwise picks at random among the pegs where its piece would not let the human complete a line directly on top. If every open peg would, it picks at random among them all.
- **Expert**: looks a fixed number of drops ahead, for both players. It picks at random among drops it rates equally good.

Expert should beat most casual players but need not be perfect. Choose the number of drops by timing it on the user's computer, so that it takes no more than about 2 seconds. The number is fixed so that Expert is equally strong on every computer.

## Choosing a difficulty

- Four small buttons under **New game**, labelled Easy, Medium, Hard and Expert, with the current one highlighted.
- The game opens on Easy. Nothing is saved between runs.
- Clicking the current difficulty does nothing.
- Clicking another starts a new game at once, even while the computer is thinking or a piece is falling.
- An unfinished game is abandoned: it isn't counted, and the same player starts again. After a finished game, the starter alternates as usual. Alternation runs across the whole match, not per difficulty.

## Tally

Each difficulty has its own tally, and the screen shows the current one's. Switching back to a difficulty brings its tally back. All of them reset when the window closes.

## Done when

- The rules for each difficulty, the tallies and who starts after a change are covered by tests in `rules`.
- In the running game, all four buttons work, the board keeps turning smoothly while Expert thinks, and Expert's thinking time has been measured.
- Changing difficulty or clicking **New game** while Expert is thinking never puts its drop into the new game.

## Pointers

- A difficulty is an implementation of `ComputerPlayer` in the `rules` package. Today a single one is passed to `GameController` in `Application`.
- `GameController.update` calls `choosePeg` on the thread that draws the window, so Expert has to think on another one. `Board` is mutable and not thread-safe, so give it a copy.
- `Match` holds the single tally and decides who starts.
- `Hud` and `GameController` currently assume there is only one button.
- `CLAUDE.md` says how a new difficulty is added; update it if that changes.

## Out of scope

- A start screen, saved settings or saved results.

## Comments

**2026-12-27, Claude:** Built. Expert looks 7 drops ahead. Over 180 automated games on the development computer it won every one, against Easy, Medium and Hard; its longest choice took 0.7 seconds and most took under 0.1. Looking 8 ahead took up to 4.5 seconds.

Checked in the running game with a script that sent simulated mouse events: all four buttons switch as described; changing difficulty while a piece falls, or clicking New game while Expert is choosing, leaves the new board empty; tallies return on switching back; the slowest frame while the computer was choosing took 7 milliseconds. The board also rotated while Expert was choosing.
