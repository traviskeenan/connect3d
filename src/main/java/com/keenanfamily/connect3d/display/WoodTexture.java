package com.keenanfamily.connect3d.display;

import java.nio.ByteBuffer;

import com.jme3.math.FastMath;
import com.jme3.texture.Image;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;

/** Draws a simple wood grain, so the game needs no image files. */
final class WoodTexture {

	private static final int SIZE = 512;

	private WoodTexture() {
	}

	static Texture create() {
		ByteBuffer pixels = BufferUtils.createByteBuffer(SIZE * SIZE * 4);
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				float u = FastMath.TWO_PI * x / SIZE;
				float v = FastMath.TWO_PI * y / SIZE;
				// Whole-number frequencies, so the texture repeats without a seam
				float warp = 1.1f * FastMath.sin(u + 2 * FastMath.sin(v)) + 0.4f * FastMath.sin(3 * u + v);
				float broad = 0.5f + 0.5f * FastMath.sin(5 * v + warp);
				float fine = 0.5f + 0.5f * FastMath.sin(47 * v + 3 * warp + FastMath.sin(2 * u));
				float shade = 0.88f + 0.07f * broad + 0.05f * fine;
				pixels.put((byte) (214 * shade)).put((byte) (160 * shade)).put((byte) (102 * shade)).put((byte) 255);
			}
		}
		pixels.flip();
		Texture2D texture = new Texture2D(new Image(Image.Format.RGBA8, SIZE, SIZE, pixels, ColorSpace.sRGB));
		texture.setWrap(Texture.WrapMode.Repeat);
		texture.setMinFilter(Texture.MinFilter.Trilinear);
		texture.setAnisotropicFilter(8);
		return texture;
	}
}
