package com.keenanfamily.connect3d.display;

import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

/** Rotates the view around the board, which looks to the player as if the board itself is turning. */
public class OrbitCamera {

	private static final Vector3f CENTER = new Vector3f(0, 0.8f, 0);
	private static final float RADIANS_PER_PIXEL = 0.008f;
	private static final float MIN_TILT = 4 * FastMath.DEG_TO_RAD;
	private static final float MAX_TILT = 89 * FastMath.DEG_TO_RAD;
	private static final float MIN_DISTANCE = 7;
	private static final float MAX_DISTANCE = 22;

	private final Camera camera;
	private float turn;
	private float tilt;
	private float distance;

	public OrbitCamera(Camera camera) {
		this.camera = camera;
		camera.setFrustumPerspective(40, (float) camera.getWidth() / camera.getHeight(), 0.1f, 100);
		reset();
	}

	public void reset() {
		turn = 25 * FastMath.DEG_TO_RAD;
		tilt = 32 * FastMath.DEG_TO_RAD;
		distance = 13;
		apply();
	}

	public void rotate(int pixelsRight, int pixelsUp) {
		turn = (turn - pixelsRight * RADIANS_PER_PIXEL) % FastMath.TWO_PI;
		tilt = FastMath.clamp(tilt - pixelsUp * RADIANS_PER_PIXEL, MIN_TILT, MAX_TILT);
		apply();
	}

	/** Zooms in for a positive number of wheel notches and out for a negative one. */
	public void zoom(float notches) {
		distance = FastMath.clamp(distance * FastMath.pow(0.9f, notches), MIN_DISTANCE, MAX_DISTANCE);
		apply();
	}

	private void apply() {
		Vector3f offset = new Vector3f(
				FastMath.sin(turn) * FastMath.cos(tilt),
				FastMath.sin(tilt),
				FastMath.cos(turn) * FastMath.cos(tilt)).multLocal(distance);
		camera.setLocation(CENTER.add(offset));
		camera.lookAt(CENTER, Vector3f.UNIT_Y);
	}
}
