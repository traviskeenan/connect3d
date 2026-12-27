# Package the game for family and friends

Status: needs-triage

The game currently needs JDK 25 and a Maven command. Produce something other people can open with a double-click, without installing Java themselves.

## To decide

- Which systems to support: Windows, macOS or both, and whether any Macs are Intel or Apple silicon.
- How people will get it, such as a download from GitHub Releases.
- Whether to pay for code signing. Without it, Windows and macOS are likely to warn people before opening the game.

## Pointers

- `jpackage`, included in the JDK, bundles an app with its own Java, but has to run on each system it builds for. GitHub Actions could provide those machines.
- The game has only been run on Linux, so it needs testing on each system.
- On macOS, check whether the engine needs extra Java launch options.
