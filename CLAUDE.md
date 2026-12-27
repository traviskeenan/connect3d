# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Connect3D is a 3D Connect 4 desktop game, one person against the computer, written in plain Java on jMonkeyEngine (which runs on OpenGL). `CONTEXT.md` defines the terms used in the code; `docs/adr/` records why it is built this way.

## Commands

Use the Maven wrapper. Requires JDK 25.

```bash
./mvnw compile exec:exec             # run the game
./mvnw test                          # run all tests
./mvnw test -Dtest=GameTest                              # one test class
./mvnw test -Dtest=GameTest#everyOneOfThe76LinesWins     # one test method
packaging/package.sh 1.0.0           # package the game for this system, into target/package/
```

No linter or formatter is configured. Java sources and `pom.xml` are indented with tabs.

## Architecture

- **`rules`** is the game itself and must not import jMonkeyEngine or `display`. `Match` holds the current `Game`, the tally and who starts next; `Game.drop` is the only way to change a `Board`. All automated tests are here, through these public classes.
- **`display`** draws the game and handles input. `GameController` connects the two: it turns mouse events into drops, asks the rules what is allowed, and paces the computer's turn. It has no automated tests, so check changes by running the game.
- **`Application`** opens the window, sets up the lights and wires everything together.

Things that aren't obvious from one file:

- The rules update as soon as a piece is dropped, while `BoardView` is still animating the fall. `GameController` waits for the piece to land before showing the result or starting the next turn.
- The board never moves. `OrbitCamera` moves the camera around it, so world coordinates for pegs and spaces are fixed.
- `Difficulty` maps each difficulty to its `ComputerPlayer`. A new one also needs a label in `Hud`.
- `GameController` runs `choosePeg` on another thread, on a copy of the board, because Expert can take long enough to freeze the window. A `ComputerPlayer` must therefore not keep mutable state between calls, apart from its random generator, which has to be thread-safe.
- Gamma correction is turned off, so colors are plain sRGB values; don't use `setAsSrgb`. `ColorRGBA.mult` also scales alpha, which makes pieces see-through.

## Releases

Pushing a tag such as `v1.0.0` runs `.github/workflows/release.yml`, which packages the game for each system and publishes a pre-release. The README has the steps. The tag sets the version; the one in `pom.xml` isn't used. `packaging/package.sh` removes other systems' native libraries by file name, so check it after upgrading the engine. After changing the icon in `packaging/MakeIcons.java`, run it and commit the results. When a library is added or upgraded, update `packaging/licenses/`.

## Agent skills

### Issue tracker

Issues and specs are local markdown files under `.scratch/<feature>/`. See `docs/agents/issue-tracker.md`.

### Triage labels

The five default roles: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `CONTEXT.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.
