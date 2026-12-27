package com.keenanfamily.connect3d.display;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.jme3.asset.AssetManager;
import com.jme3.collision.CollisionResults;
import com.jme3.material.Material;
import com.jme3.material.RenderState.BlendMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue.Bucket;
import com.jme3.renderer.queue.RenderQueue.ShadowMode;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial.CullHint;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.scene.shape.Torus;
import com.jme3.texture.Texture;
import com.keenanfamily.connect3d.rules.Board;
import com.keenanfamily.connect3d.rules.Peg;
import com.keenanfamily.connect3d.rules.Player;
import com.keenanfamily.connect3d.rules.Space;

/** The board and its pieces in 3D. The top of the base is at height 0. */
public class BoardView {

	private static final float PEG_SPACING = 1.5f;
	private static final float PEG_RADIUS = 0.09f;
	private static final float LAYER_HEIGHT = 0.64f;
	private static final float PEG_HEIGHT = Board.SIZE * LAYER_HEIGHT + 0.3f;
	private static final float BASE_THICKNESS = 0.35f;
	/** Generous, so a peg is easy to point at. */
	private static final float POINTING_RADIUS = 0.5f;
	private static final float DROP_HEIGHT = PEG_HEIGHT + 0.5f;
	private static final float GRAVITY = 16;

	private static final ColorRGBA RED = new ColorRGBA(0.84f, 0.13f, 0.11f, 1);
	private static final ColorRGBA YELLOW = new ColorRGBA(0.98f, 0.79f, 0.10f, 1);
	private static final ColorRGBA PEG_TINT = ColorRGBA.White;
	private static final ColorRGBA HIGHLIGHTED_PEG_TINT = new ColorRGBA(1.5f, 1.5f, 1.35f, 1);

	private final AssetManager assets;
	private final Node node = new Node("board");
	private final Node pointingTargets = new Node("pointing targets");
	private final Map<Geometry, Peg> pegsByTarget = new HashMap<>();
	private final Map<Peg, Material> pegMaterials = new HashMap<>();
	private final Map<Space, Geometry> pieces = new HashMap<>();
	private final Mesh pieceMesh = new Torus(40, 24, 0.24f, 0.34f);
	private final Geometry preview;
	private final Geometry marker;

	private Peg highlightedPeg;
	private Geometry fallingPiece;
	private float fallingTo;
	private float fallingSpeed;
	private Collection<Space> winningSpaces = List.of();
	private float pulse;

	public BoardView(AssetManager assets) {
		this.assets = assets;
		Texture wood = WoodTexture.create();

		float halfWidth = Board.SIZE * PEG_SPACING / 2 + 0.1f;
		Geometry base = new Geometry("base", new Box(halfWidth, BASE_THICKNESS / 2, halfWidth));
		base.setLocalTranslation(0, -BASE_THICKNESS / 2, 0);
		base.setMaterial(woodMaterial(wood));
		base.setShadowMode(ShadowMode.CastAndReceive);
		node.attachChild(base);

		for (Peg peg : Peg.ALL) {
			addPeg(peg, wood);
		}
		pointingTargets.setCullHint(CullHint.Always);
		node.attachChild(pointingTargets);

		preview = pieceGeometry("preview", RED);
		preview.getMaterial().setColor("Diffuse", withAlpha(RED, 0.45f));
		preview.getMaterial().getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
		preview.setQueueBucket(Bucket.Transparent);
		preview.setShadowMode(ShadowMode.Off);

		marker = new Geometry("latest piece marker", new Torus(48, 12, 0.035f, 0.6f));
		marker.rotate(FastMath.HALF_PI, 0, 0);
		Material white = new Material(assets, "Common/MatDefs/Misc/Unshaded.j3md");
		white.setColor("Color", ColorRGBA.White);
		marker.setMaterial(white);
	}

	public Node node() {
		return node;
	}

	/** The nearest peg along the ray, if it meets one. */
	public Optional<Peg> pegAt(Ray ray) {
		CollisionResults hits = new CollisionResults();
		pointingTargets.collideWith(ray, hits);
		if (hits.size() == 0) {
			return Optional.empty();
		}
		return Optional.of(pegsByTarget.get(hits.getClosestCollision().getGeometry()));
	}

	/** Highlights the peg and shows where a piece dropped on it would land. */
	public void showPreview(Space space) {
		hidePreview();
		highlightedPeg = space.peg();
		pegMaterials.get(highlightedPeg).setColor("Diffuse", HIGHLIGHTED_PEG_TINT);
		preview.setLocalTranslation(center(space));
		node.attachChild(preview);
	}

	public void hidePreview() {
		if (highlightedPeg != null) {
			pegMaterials.get(highlightedPeg).setColor("Diffuse", PEG_TINT);
			highlightedPeg = null;
		}
		preview.removeFromParent();
	}

	/** Starts a piece falling down its peg to the given space. */
	public void drop(Space space, Player player) {
		Geometry piece = pieceGeometry("piece", player == Player.HUMAN ? RED : YELLOW);
		Vector3f landing = center(space);
		piece.setLocalTranslation(landing.x, DROP_HEIGHT, landing.z);
		node.attachChild(piece);
		pieces.put(space, piece);
		fallingPiece = piece;
		fallingTo = landing.y;
		fallingSpeed = 0;
	}

	public boolean isPieceFalling() {
		return fallingPiece != null;
	}

	/** Rings the computer's latest piece, so it is easy to spot. */
	public void markLatest(Space space) {
		marker.setLocalTranslation(center(space));
		node.attachChild(marker);
	}

	public void clearMark() {
		marker.removeFromParent();
	}

	/** Makes the winning pieces pulse and darkens all the others. */
	public void highlightWin(Collection<Space> spaces) {
		winningSpaces = spaces;
		pulse = 0;
		pieces.forEach((space, piece) -> {
			if (!spaces.contains(space)) {
				Material material = piece.getMaterial();
				ColorRGBA color = material.getParamValue("Diffuse");
				setColor(material, scaled(color, 0.4f));
			}
		});
	}

	public void clear() {
		hidePreview();
		clearMark();
		pieces.values().forEach(Geometry::removeFromParent);
		pieces.clear();
		fallingPiece = null;
		winningSpaces = List.of();
	}

	public void update(float seconds) {
		if (fallingPiece != null) {
			fallingSpeed += GRAVITY * seconds;
			Vector3f position = fallingPiece.getLocalTranslation().clone();
			position.y = Math.max(fallingTo, position.y - fallingSpeed * seconds);
			fallingPiece.setLocalTranslation(position);
			if (position.y == fallingTo) {
				fallingPiece = null;
			}
		}
		if (!winningSpaces.isEmpty()) {
			pulse += seconds;
			float glow = 0.5f - 0.5f * FastMath.cos(pulse * 5);
			for (Space space : winningSpaces) {
				Material material = pieces.get(space).getMaterial();
				ColorRGBA color = material.getParamValue("Diffuse");
				ColorRGBA lit = new ColorRGBA().interpolateLocal(color, ColorRGBA.White, 0.6f * glow);
				material.setColor("Ambient", scaled(lit, 1 + glow));
			}
		}
	}

	private void addPeg(Peg peg, Texture wood) {
		Vector3f middle = center(new Space(peg, 0)).setY(PEG_HEIGHT / 2);

		Geometry post = new Geometry("peg", new Cylinder(2, 24, PEG_RADIUS, PEG_HEIGHT, true));
		post.rotate(FastMath.HALF_PI, 0, 0);
		post.setLocalTranslation(middle);
		post.setMaterial(woodMaterial(wood));
		post.setShadowMode(ShadowMode.CastAndReceive);
		node.attachChild(post);
		pegMaterials.put(peg, post.getMaterial());

		Geometry target = new Geometry("pointing target", new Cylinder(2, 16, POINTING_RADIUS, PEG_HEIGHT, true));
		target.rotate(FastMath.HALF_PI, 0, 0);
		target.setLocalTranslation(middle);
		target.setMaterial(post.getMaterial());
		pointingTargets.attachChild(target);
		pegsByTarget.put(target, peg);
	}

	private Geometry pieceGeometry(String name, ColorRGBA color) {
		Geometry piece = new Geometry(name, pieceMesh);
		// A torus stands upright; lay it flat, then stretch it to fill its layer
		piece.rotate(FastMath.HALF_PI, 0, 0);
		piece.setLocalScale(1, 1, LAYER_HEIGHT / 0.48f);
		Material material = new Material(assets, "Common/MatDefs/Light/Lighting.j3md");
		material.setBoolean("UseMaterialColors", true);
		setColor(material, color);
		material.setColor("Specular", scaled(ColorRGBA.White, 0.35f));
		material.setFloat("Shininess", 48);
		piece.setMaterial(material);
		// Pieces don't receive shadows: on a surface this curved they show up as streaks
		piece.setShadowMode(ShadowMode.Cast);
		return piece;
	}

	private Material woodMaterial(Texture wood) {
		Material material = new Material(assets, "Common/MatDefs/Light/Lighting.j3md");
		material.setTexture("DiffuseMap", wood);
		material.setBoolean("UseMaterialColors", true);
		setColor(material, PEG_TINT);
		return material;
	}

	private static void setColor(Material material, ColorRGBA color) {
		material.setColor("Diffuse", color);
		material.setColor("Ambient", color);
	}

	/** Brightens or darkens a color without changing its opacity, as {@link ColorRGBA#mult(float)} would. */
	private static ColorRGBA scaled(ColorRGBA color, float brightness) {
		return new ColorRGBA(color.r * brightness, color.g * brightness, color.b * brightness, color.a);
	}

	private static ColorRGBA withAlpha(ColorRGBA color, float alpha) {
		return new ColorRGBA(color.r, color.g, color.b, alpha);
	}

	private static Vector3f center(Space space) {
		float middle = (Board.SIZE - 1) / 2f;
		return new Vector3f(
				(space.peg().x() - middle) * PEG_SPACING,
				(space.layer() + 0.5f) * LAYER_HEIGHT,
				(space.peg().z() - middle) * PEG_SPACING);
	}
}
