package com.keenanfamily.connect3d;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.imageio.ImageIO;

import com.jme3.app.SimpleApplication;
import com.jme3.app.state.AppState;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.shadow.DirectionalLightShadowRenderer;
import com.jme3.shadow.EdgeFilteringMode;
import com.jme3.system.AppSettings;
import com.keenanfamily.connect3d.display.BoardView;
import com.keenanfamily.connect3d.display.GameController;
import com.keenanfamily.connect3d.display.Hud;
import com.keenanfamily.connect3d.display.OrbitCamera;
import com.keenanfamily.connect3d.rules.Match;

public class Application extends SimpleApplication {

	private GameController controller;

	public Application() {
		// No app states: this leaves out jMonkeyEngine's fly camera, debug keys and statistics
		super(new AppState[0]);
		AppSettings settings = new AppSettings(true);
		settings.setTitle(title());
		addIcon(settings);
		settings.setWindowSize(1280, 800);
		settings.setResizable(true);
		settings.setSamples(4);
		settings.setVSync(true);
		// Not applied by every graphics driver, so without this, colours would vary between computers
		settings.setGammaCorrection(false);
		settings.setAudioRenderer(null);
		setSettings(settings);
		setShowSettings(false);
		setPauseOnLostFocus(false);
	}

	public static void main(String[] args) {
		Logger.getLogger("com.jme3").setLevel(Level.WARNING);
		new Application().start();
	}

	/** Includes the version in a packaged game, where jpackage's launcher sets this property. */
	private static String title() {
		String version = System.getProperty("jpackage.app-version");
		return version == null ? "Connect3D" : "Connect3D " + version;
	}

	private static void addIcon(AppSettings settings) {
		// On macOS the icon comes from the app itself, and loading an image here could start AWT, which can hang
		// when the game runs on the main thread
		if (System.getProperty("os.name").startsWith("Mac")) {
			return;
		}
		try {
			settings.setIcons(new BufferedImage[] {ImageIO.read(Application.class.getResource("/icon.png"))});
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@Override
	public void simpleInitApp() {
		if (inputManager.hasMapping(INPUT_MAPPING_EXIT)) {
			inputManager.deleteMapping(INPUT_MAPPING_EXIT);
		}
		viewPort.setBackgroundColor(new ColorRGBA(0.80f, 0.85f, 0.89f, 1));
		addLights();

		BoardView boardView = new BoardView(assetManager);
		rootNode.attachChild(boardView.node());
		Hud hud = new Hud(assetManager, guiFont, guiNode);
		controller = new GameController(new Match(), new Random(), boardView, new OrbitCamera(cam), hud, cam);
		inputManager.addRawInputListener(controller);
	}

	@Override
	public void simpleUpdate(float secondsPerFrame) {
		controller.update(secondsPerFrame);
	}

	private void addLights() {
		DirectionalLight sun = new DirectionalLight(new Vector3f(-0.5f, -1.2f, -0.35f).normalizeLocal(),
				ColorRGBA.White.mult(0.75f));
		rootNode.addLight(sun);
		rootNode.addLight(new DirectionalLight(new Vector3f(0.6f, -0.3f, 0.7f).normalizeLocal(),
				ColorRGBA.White.mult(0.25f)));
		rootNode.addLight(new AmbientLight(ColorRGBA.White.mult(0.45f)));

		DirectionalLightShadowRenderer shadows = new DirectionalLightShadowRenderer(assetManager, 2048, 2);
		shadows.setLight(sun);
		shadows.setShadowIntensity(0.4f);
		shadows.setEdgeFilteringMode(EdgeFilteringMode.PCFPOISSON);
		viewPort.addProcessor(shadows);
	}
}
