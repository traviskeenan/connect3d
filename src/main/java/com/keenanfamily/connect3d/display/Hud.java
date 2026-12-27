package com.keenanfamily.connect3d.display;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;
import com.keenanfamily.connect3d.rules.Tally;

/** The status line, the tally and the New game button, drawn over the board. */
public class Hud {

	private static final float MARGIN = 24;
	private static final float BUTTON_WIDTH = 150;
	private static final float BUTTON_HEIGHT = 44;
	private static final ColorRGBA TEXT = new ColorRGBA(0.16f, 0.19f, 0.24f, 1);
	private static final ColorRGBA BUTTON = new ColorRGBA(0.20f, 0.34f, 0.50f, 1);
	private static final ColorRGBA BUTTON_HOVERED = new ColorRGBA(0.28f, 0.46f, 0.66f, 1);

	private final BitmapText status;
	private final BitmapText tally;
	private final BitmapText buttonLabel;
	private final Geometry button;
	private int width;
	private int height;

	public Hud(AssetManager assets, BitmapFont font, Node parent) {
		status = text(font, 30, TEXT);
		tally = text(font, 20, TEXT);
		button = new Geometry("new game button", new Quad(BUTTON_WIDTH, BUTTON_HEIGHT));
		Material material = new Material(assets, "Common/MatDefs/Misc/Unshaded.j3md");
		material.setColor("Color", BUTTON);
		button.setMaterial(material);
		buttonLabel = text(font, 22, ColorRGBA.White);
		buttonLabel.setText("New game");
		parent.attachChild(status);
		parent.attachChild(tally);
		parent.attachChild(button);
		parent.attachChild(buttonLabel);
	}

	public void setStatus(String text) {
		status.setText(text);
	}

	public void setTally(Tally counts) {
		tally.setText("You " + counts.humanWins() + "   Computer " + counts.computerWins() + "   Draws " + counts.draws());
	}

	public boolean isOverButton(float x, float y) {
		float left = button.getLocalTranslation().x;
		float bottom = button.getLocalTranslation().y;
		return x >= left && x <= left + BUTTON_WIDTH && y >= bottom && y <= bottom + BUTTON_HEIGHT;
	}

	public void setButtonHovered(boolean hovered) {
		button.getMaterial().setColor("Color", hovered ? BUTTON_HOVERED : BUTTON);
	}

	/** Keeps everything in its corner when the window changes size. */
	public void layOut(int windowWidth, int windowHeight) {
		if (windowWidth == width && windowHeight == height) {
			return;
		}
		width = windowWidth;
		height = windowHeight;
		status.setLocalTranslation(MARGIN, height - MARGIN, 0);
		tally.setLocalTranslation(MARGIN, height - MARGIN - 44, 0);
		float left = width - MARGIN - BUTTON_WIDTH;
		float bottom = height - MARGIN - BUTTON_HEIGHT;
		button.setLocalTranslation(left, bottom, 0);
		buttonLabel.setLocalTranslation(
				left + (BUTTON_WIDTH - buttonLabel.getLineWidth()) / 2,
				bottom + (BUTTON_HEIGHT + buttonLabel.getLineHeight()) / 2, 1);
	}

	private static BitmapText text(BitmapFont font, float size, ColorRGBA color) {
		BitmapText text = new BitmapText(font);
		text.setSize(size);
		text.setColor(color);
		return text;
	}
}
