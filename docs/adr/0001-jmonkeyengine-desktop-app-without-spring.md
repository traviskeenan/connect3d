# Desktop app on jMonkeyEngine, without Spring Boot

Connect3D is a desktop game written entirely in Java on jMonkeyEngine, which runs on top of OpenGL and supplies the camera, lighting and click detection. The project was generated as a Spring Boot application, but we are removing Spring: the engine owns the window and main loop, so Spring would add startup work and dependencies with little benefit.

## Considered Options

- **Browser game with Three.js, served by Spring Boot**: nothing for players to install and an easier route to online play, but the visual part would not be Java.
- **OpenGL directly through LWJGL**: full control, but we would have to write the shaders, camera, lighting and click detection ourselves.

## Consequences

Sharing the game with people on other systems will mean packaging it for each one, rather than sending a link.
