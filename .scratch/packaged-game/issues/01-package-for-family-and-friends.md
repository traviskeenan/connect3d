# Package the game for family and friends

Status: ready-for-agent

The game currently needs JDK 25 and a Maven command. Produce something other people can unpack and open with a double-click, without installing Java themselves.

## Downloads

One per system, each bundling its own Java and only that system's native libraries:

- **Windows (Intel/AMD)**: a `.zip`.
- **macOS (Apple silicon)**: a `.zip` containing the app.
- **Linux (Intel/AMD)**: a `.tar.gz`.

There are no installers and no code signing. Each download includes the licence notices for Java, the engine and its libraries.

## Releases

- Pushing a version tag such as `v1.0.0` makes GitHub Actions run the tests, build all three downloads and publish them on GitHub Releases. If any part fails, nothing is published.
- The release is published as a **pre-release**, not a draft: only people with write access can see drafts, so testers couldn't download one. Travis unticks "pre-release" once testing passes, so people get exactly the files that were tested.
- The first version is 1.0.0.
- Updates are occasional and people download them by hand.
- Every release page opens with instructions, added automatically: which file to pick, how to unpack it (on Windows, extract the whole zip first) and how to get past the Windows and macOS warnings.
- The README links to the latest release instead of repeating the instructions.

## In the game

- The window title shows the version, such as "Connect3D 1.0.0".
- The game has a simple icon based on the board and pieces. Show Travis a draft before using it.

## Done when

The agent's part:

- A version tag produces a pre-release with all three downloads and the instructions.
- The Linux download has been opened and played on the development computer.

Then each tester downloads the file from GitHub in a browser, so that the real warning appears. Travis tests Windows (on a work machine) and Linux; Travis's son tests macOS.

1. It opens by following only the written instructions.
2. The title shows the right version, and the icon appears.
3. The board, pieces, shadows and text look right, and dragging the view is smooth.
4. A full game on Expert finishes, and the result and tally are right.
5. Resizing and closing the window work.

Do all of this for 1.0.0 and after engine or Java upgrades. For smaller updates, opening the game and playing one game is enough.

## Pointers

- `jpackage`, included in the JDK, bundles an app with its own Java, but has to run on each system it builds for. `--type app-image` makes an unpacked app rather than an installer.
- `jpackage` has not accepted macOS versions starting with 0, hence 1.0.0. The version in `pom.xml` is still `0.0.1-SNAPSHOT`.
- The packaged game needs `--enable-native-access=ALL-UNNAMED`, as in `pom.xml`.
- macOS probably also needs `-XstartOnFirstThread`: the engine creates its window on the calling thread, and macOS requires OpenGL on the main thread. Not yet confirmed on a Mac.
- A trial Linux package with every system's native libraries was 128 MB compressed and 213 MB unpacked. It started and ran for 12 seconds, but nobody looked at the window.
- The macOS zip has to keep the app's symbolic links and file permissions.
- The repository is public, so GitHub's standard build machines are free.

## Out of scope

- Intel Macs and Windows on ARM.
- Code signing. If the macOS steps put people off, Apple's $99 a year is the first thing to reconsider.
- Installers, and checking for updates from inside the game.
- A licence for the game's own code.

## Comments

**2026-12-27, Claude:** Built the packaging script, release workflow, release page instructions, icon and version in the title. The Linux download is 67 MB (149 MB unpacked). Extracted to a fresh folder, it opened, drew the board correctly and showed "Connect3D 1.0.0"; a game has not been played in it yet.

- Not run yet: the workflow, and so the Windows and macOS downloads. A pull request that changes the packaging builds all three without publishing, and tries opening the game on Windows and macOS.
- Travis approved the icon.
- On Linux, the engine doesn't set the window icon under Wayland, and an unpacked program has no icon in the file manager. Check 2's icon applies to Windows and macOS only.
- The engine draws through ANGLE by default rather than the system's OpenGL. It still opens its window on the calling thread, so the macOS option is still included.
