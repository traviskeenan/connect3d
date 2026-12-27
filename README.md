# Connect3D

A 3D take on Connect 4: you and the computer take turns dropping pieces onto a 4×4 board of pegs, and the first to line up four in any direction wins.

**[Download the latest version](https://github.com/traviskeenan/connect3d/releases/latest)** for Windows, Mac (Apple silicon) or Linux. That page explains how to open it.

## Running from source

With JDK 25 installed:

```bash
./mvnw compile exec:exec
```

## Releasing a version

1. Push a version tag, such as `git tag v1.0.0 && git push origin v1.0.0`. GitHub Actions tests and packages the game, then publishes a pre-release.
2. Test each download, taken from the release page in a browser.
3. Edit the release and untick **Set as a pre-release**. The download link above now points to it.

If a test fails, fix the problem and release the next number.
