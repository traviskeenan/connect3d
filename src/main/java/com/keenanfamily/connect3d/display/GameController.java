package com.keenanfamily.connect3d.display;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.RawInputListener;
import com.jme3.input.event.JoyAxisEvent;
import com.jme3.input.event.JoyButtonEvent;
import com.jme3.input.event.KeyInputEvent;
import com.jme3.input.event.MouseButtonEvent;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.input.event.TouchEvent;
import com.jme3.math.Ray;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.keenanfamily.connect3d.rules.ComputerPlayer;
import com.keenanfamily.connect3d.rules.Game;
import com.keenanfamily.connect3d.rules.Match;
import com.keenanfamily.connect3d.rules.Peg;
import com.keenanfamily.connect3d.rules.Player;
import com.keenanfamily.connect3d.rules.Space;

/** Turns mouse and keyboard input into drops and rotations, and paces the computer's turns. */
public class GameController implements RawInputListener {

	private static final float COMPUTER_PAUSE_SECONDS = 0.5f;
	private static final float DOUBLE_CLICK_SECONDS = 0.4f;
	/** How far the mouse may slip during a click before it counts as a drag. */
	private static final int DRAG_PIXELS = 5;
	private static final float WHEEL_UNITS_PER_NOTCH = 120;

	private final Match match;
	private final ComputerPlayer computer;
	private final BoardView boardView;
	private final OrbitCamera orbit;
	private final Hud hud;
	private final Camera camera;

	private float clock;
	private float computerDropsAt;
	private Space latestSpace;

	private int mouseX = -1;
	private int mouseY = -1;
	private boolean pressed;
	private boolean pressedOnButton;
	private boolean dragging;
	private int pressX;
	private int pressY;
	private Peg lastClickedPeg;
	private float lastClickAt;

	public GameController(Match match, ComputerPlayer computer, BoardView boardView, OrbitCamera orbit, Hud hud,
			Camera camera) {
		this.match = match;
		this.computer = computer;
		this.boardView = boardView;
		this.orbit = orbit;
		this.hud = hud;
		this.camera = camera;
		hud.setTally(match.tally());
		startTurn();
	}

	public void update(float seconds) {
		clock += seconds;
		hud.layOut(camera.getWidth(), camera.getHeight());

		boolean wasFalling = boardView.isPieceFalling();
		boardView.update(seconds);
		if (wasFalling && !boardView.isPieceFalling()) {
			pieceLanded();
		}

		Game game = match.game();
		if (!game.isOver() && game.turn() == Player.COMPUTER && !boardView.isPieceFalling() && clock >= computerDropsAt) {
			drop(computer.choosePeg(game.board()));
		}
		updatePointer();
	}

	private void startTurn() {
		if (match.game().turn() == Player.HUMAN) {
			hud.setStatus("Your turn");
		} else {
			hud.setStatus("Computer's turn");
			computerDropsAt = clock + COMPUTER_PAUSE_SECONDS;
		}
	}

	private void drop(Peg peg) {
		Player player = match.game().turn();
		boardView.hidePreview();
		boardView.clearMark();
		latestSpace = match.game().drop(peg);
		boardView.drop(latestSpace, player);
		if (player == Player.HUMAN && !match.game().isOver()) {
			hud.setStatus("Computer's turn");
		}
	}

	private void pieceLanded() {
		Game game = match.game();
		boolean computerDropped = game.turn() == Player.HUMAN;
		if (computerDropped) {
			boardView.markLatest(latestSpace);
		}
		if (game.isOver()) {
			showResult(game);
		} else {
			startTurn();
		}
	}

	private void showResult(Game game) {
		hud.setStatus(game.winner()
				.map(winner -> winner == Player.HUMAN ? "You win!" : "The computer wins")
				.orElse("It's a draw"));
		hud.setTally(match.tally());
		if (game.winner().isPresent()) {
			Set<Space> winning = game.winningLines().stream()
					.flatMap(line -> line.spaces().stream())
					.collect(Collectors.toSet());
			boardView.highlightWin(winning);
		}
	}

	private void newGame() {
		match.newGame();
		boardView.clear();
		lastClickedPeg = null;
		hud.setTally(match.tally());
		startTurn();
	}

	private boolean humanMayDrop() {
		Game game = match.game();
		return !game.isOver() && game.turn() == Player.HUMAN && !boardView.isPieceFalling();
	}

	/** Runs every frame, since the board can turn or change under a mouse that is still. */
	private void updatePointer() {
		boolean overButton = hud.isOverButton(mouseX, mouseY);
		hud.setButtonHovered(overButton && !dragging);
		Optional<Space> landing = humanMayDrop() && !dragging
				? pegUnderMouse().flatMap(match.game().board()::landingSpace)
				: Optional.empty();
		landing.ifPresentOrElse(boardView::showPreview, boardView::hidePreview);
	}

	private Optional<Peg> pegUnderMouse() {
		if (mouseX < 0 || hud.isOverButton(mouseX, mouseY)) {
			return Optional.empty();
		}
		Vector2f mouse = new Vector2f(mouseX, mouseY);
		Vector3f near = camera.getWorldCoordinates(mouse, 0);
		Vector3f far = camera.getWorldCoordinates(mouse, 1);
		return boardView.pegAt(new Ray(near, far.subtractLocal(near).normalizeLocal()));
	}

	private void clicked() {
		if (pressedOnButton) {
			if (hud.isOverButton(mouseX, mouseY)) {
				newGame();
			}
			return;
		}
		Peg peg = humanMayDrop() ? pegUnderMouse().orElse(null) : null;
		boolean doubleClick = peg != null && peg.equals(lastClickedPeg)
				&& clock - lastClickAt <= DOUBLE_CLICK_SECONDS;
		if (doubleClick) {
			lastClickedPeg = null;
			if (!match.game().board().isFull(peg)) {
				drop(peg);
			}
		} else {
			lastClickedPeg = peg;
			lastClickAt = clock;
		}
	}

	@Override
	public void onMouseMotionEvent(MouseMotionEvent event) {
		mouseX = event.getX();
		mouseY = event.getY();
		if (event.getDeltaWheel() != 0) {
			orbit.zoom(event.getDeltaWheel() / WHEEL_UNITS_PER_NOTCH);
		}
		if (!pressed || pressedOnButton) {
			return;
		}
		if (dragging) {
			orbit.rotate(event.getDX(), event.getDY());
		} else if (Math.abs(mouseX - pressX) > DRAG_PIXELS || Math.abs(mouseY - pressY) > DRAG_PIXELS) {
			dragging = true;
			lastClickedPeg = null;
			orbit.rotate(mouseX - pressX, mouseY - pressY);
		}
	}

	@Override
	public void onMouseButtonEvent(MouseButtonEvent event) {
		if (event.getButtonIndex() != MouseInput.BUTTON_LEFT) {
			return;
		}
		mouseX = event.getX();
		mouseY = event.getY();
		if (event.isPressed()) {
			pressed = true;
			dragging = false;
			pressX = mouseX;
			pressY = mouseY;
			pressedOnButton = hud.isOverButton(mouseX, mouseY);
		} else if (pressed) {
			if (!dragging) {
				clicked();
			}
			pressed = false;
			dragging = false;
		}
	}

	@Override
	public void onKeyEvent(KeyInputEvent event) {
		if (event.getKeyCode() == KeyInput.KEY_R && event.isPressed() && !event.isRepeating()) {
			orbit.reset();
		}
	}

	@Override
	public void beginInput() {
	}

	@Override
	public void endInput() {
	}

	@Override
	public void onJoyAxisEvent(JoyAxisEvent event) {
	}

	@Override
	public void onJoyButtonEvent(JoyButtonEvent event) {
	}

	@Override
	public void onTouchEvent(TouchEvent event) {
	}
}
