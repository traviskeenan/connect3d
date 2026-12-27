package com.keenanfamily.connect3d.display;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;
import com.keenanfamily.connect3d.rules.Difficulty;
import com.keenanfamily.connect3d.rules.Tally;

/** The status line, the tally, and the New game and difficulty buttons, drawn over the board. */
public class Hud {

	private static final float MARGIN = 24;
	private static final float BUTTON_WIDTH = 150;
	private static final float BUTTON_HEIGHT = 44;
	private static final float DIFFICULTY_HEIGHT = 32;
	private static final float GAP = 8;
	private static final ColorRGBA TEXT = new ColorRGBA(0.16f, 0.19f, 0.24f, 1);
	private static final ColorRGBA BUTTON = new ColorRGBA(0.20f, 0.34f, 0.50f, 1);
	private static final ColorRGBA BUTTON_HOVERED = new ColorRGBA(0.28f, 0.46f, 0.66f, 1);
	private static final ColorRGBA UNSELECTED = new ColorRGBA(0.66f, 0.72f, 0.78f, 1);
	private static final ColorRGBA UNSELECTED_HOVERED = new ColorRGBA(0.74f, 0.80f, 0.86f, 1);

	private final BitmapText status;
	private final BitmapText tally;
	private final Button newGame;
	private final Map<Difficulty, Button> difficulties = new EnumMap<>(Difficulty.class);
	private int width;
	private int height;

	public Hud(AssetManager assets, BitmapFont font, Node parent) {
		status = text(font, 30, TEXT);
		tally = text(font, 20, TEXT);
		parent.attachChild(status);
		parent.attachChild(tally);
		newGame = new Button(assets, font, parent, "New game", BUTTON_HEIGHT, 22);
		for (Difficulty difficulty : Difficulty.values()) {
			difficulties.put(difficulty, new Button(assets, font, parent, name(difficulty), DIFFICULTY_HEIGHT, 18));
		}
	}

	/** Sets what the buttons do when they are clicked. */
	public void onClick(Runnable newGameClicked, Consumer<Difficulty> difficultyClicked) {
		newGame.action = newGameClicked;
		difficulties.forEach((difficulty, button) -> button.action = () -> difficultyClicked.accept(difficulty));
	}

	public void setStatus(String text) {
		status.setText(text);
	}

	public void setTally(Tally counts) {
		tally.setText("You " + counts.humanWins() + "   Computer " + counts.computerWins() + "   Draws " + counts.draws());
	}

	/** Highlights this difficulty's button and no other. */
	public void setDifficulty(Difficulty current) {
		difficulties.forEach((difficulty, button) -> button.setSelected(difficulty == current));
	}

	public Optional<Button> buttonAt(float x, float y) {
		return buttons().filter(button -> button.contains(x, y)).findFirst();
	}

	/** Lights up this button and no other, or none if it is empty. */
	public void setHovered(Optional<Button> hovered) {
		buttons().forEach(button -> button.setHovered(hovered.equals(Optional.of(button))));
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
		newGame.moveTo(left, bottom);
		for (Button button : difficulties.values()) {
			bottom -= GAP + DIFFICULTY_HEIGHT;
			button.moveTo(left, bottom);
		}
	}

	private Stream<Button> buttons() {
		return Stream.concat(Stream.of(newGame), difficulties.values().stream());
	}

	private static String name(Difficulty difficulty) {
		return switch (difficulty) {
			case EASY -> "Easy";
			case MEDIUM -> "Medium";
			case HARD -> "Hard";
			case EXPERT -> "Expert";
		};
	}

	private static BitmapText text(BitmapFont font, float size, ColorRGBA color) {
		BitmapText text = new BitmapText(font);
		text.setSize(size);
		text.setColor(color);
		return text;
	}

	/** A labelled rectangle that can be clicked. */
	public static final class Button {

		private final Geometry background;
		private final BitmapText label;
		private final float height;
		private Runnable action = () -> {
		};
		private boolean selected = true;
		private boolean hovered;

		private Button(AssetManager assets, BitmapFont font, Node parent, String name, float height, float textSize) {
			this.height = height;
			background = new Geometry(name + " button", new Quad(BUTTON_WIDTH, height));
			background.setMaterial(new Material(assets, "Common/MatDefs/Misc/Unshaded.j3md"));
			label = text(font, textSize, ColorRGBA.White);
			label.setText(name);
			parent.attachChild(background);
			parent.attachChild(label);
			updateColors();
		}

		public void click() {
			action.run();
		}

		private boolean contains(float x, float y) {
			float left = background.getLocalTranslation().x;
			float bottom = background.getLocalTranslation().y;
			return x >= left && x <= left + BUTTON_WIDTH && y >= bottom && y <= bottom + height;
		}

		private void moveTo(float left, float bottom) {
			background.setLocalTranslation(left, bottom, 0);
			label.setLocalTranslation(
					left + (BUTTON_WIDTH - label.getLineWidth()) / 2,
					bottom + (height + label.getLineHeight()) / 2, 1);
		}

		private void setSelected(boolean selected) {
			this.selected = selected;
			updateColors();
		}

		private void setHovered(boolean hovered) {
			this.hovered = hovered;
			updateColors();
		}

		private void updateColors() {
			ColorRGBA color = selected
					? (hovered ? BUTTON_HOVERED : BUTTON)
					: (hovered ? UNSELECTED_HOVERED : UNSELECTED);
			background.getMaterial().setColor("Color", color);
			label.setColor(selected ? ColorRGBA.White : TEXT);
		}
	}
}
