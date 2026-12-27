import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/**
 * Draws the game's icon, a climbing diagonal, in the format each system needs. Run from the repository root with
 * {@code java packaging/MakeIcons.java} after changing it, and commit the results.
 */
public class MakeIcons {

	private static final Color RED = new Color(0.84f, 0.13f, 0.11f);
	private static final Color YELLOW = new Color(0.98f, 0.79f, 0.10f);
	private static final Color WOOD = new Color(0.72f, 0.50f, 0.30f);
	private static final Color PEG = new Color(0.90f, 0.78f, 0.60f);

	public static void main(String[] args) throws IOException {
		Path icons = Path.of("packaging/icons");
		Files.write(icons.resolve("connect3d.png"), png(512));
		Files.write(icons.resolve("connect3d.ico"), ico(16, 24, 32, 48, 64, 256));
		Files.write(icons.resolve("connect3d.icns"), icns());
		Files.write(Path.of("src/main/resources/icon.png"), png(128));
	}

	/** Coordinates are in a 100×100 square, whatever the size. */
	private static byte[] png(int size) throws IOException {
		BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g.scale(size / 100.0, size / 100.0);

		g.setPaint(new GradientPaint(0, 0, new Color(0.88f, 0.92f, 0.95f), 0, 100, new Color(0.62f, 0.72f, 0.80f)));
		g.fill(new RoundRectangle2D.Double(4, 4, 92, 92, 22, 22));

		Path2D top = new Path2D.Double();
		top.moveTo(18, 74);
		top.lineTo(82, 74);
		top.lineTo(90, 83);
		top.lineTo(10, 83);
		top.closePath();
		g.setColor(WOOD);
		g.fill(top);
		g.setColor(WOOD.darker());
		g.fill(new RoundRectangle2D.Double(10, 82.5, 80, 6.5, 2, 2));

		for (int peg = 0; peg < 4; peg++) {
			double x = 23.5 + peg * 17.7;
			g.setColor(PEG);
			g.fill(new RoundRectangle2D.Double(x - 1.8, 16, 3.6, 63, 3.6, 3.6));
			for (int layer = 0; layer <= peg; layer++) {
				piece(g, x, 72 - layer * 14.5, layer == peg ? YELLOW : RED);
			}
		}
		g.dispose();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(image, "png", out);
		return out.toByteArray();
	}

	private static void piece(Graphics2D g, double x, double y, Color color) {
		RoundRectangle2D shape = new RoundRectangle2D.Double(x - 7.8, y - 6.8, 15.6, 13.6, 13, 13);
		g.setPaint(new GradientPaint(0, (float) y - 7, blend(color, Color.WHITE, 0.25), 0, (float) y + 7,
				blend(color, Color.BLACK, 0.18)));
		g.fill(shape);
		g.setColor(blend(color, Color.BLACK, 0.4));
		g.setStroke(new BasicStroke(0.8f));
		g.draw(shape);
	}

	private static Color blend(Color from, Color to, double amount) {
		return new Color((int) (from.getRed() + (to.getRed() - from.getRed()) * amount),
				(int) (from.getGreen() + (to.getGreen() - from.getGreen()) * amount),
				(int) (from.getBlue() + (to.getBlue() - from.getBlue()) * amount));
	}

	/** Windows format: a table of sizes and positions, followed by the images as PNGs. */
	private static byte[] ico(int... sizes) throws IOException {
		ByteBuffer header = ByteBuffer.allocate(6 + 16 * sizes.length).order(ByteOrder.LITTLE_ENDIAN);
		ByteArrayOutputStream images = new ByteArrayOutputStream();
		header.putShort((short) 0).putShort((short) 1).putShort((short) sizes.length);
		for (int size : sizes) {
			byte[] image = png(size);
			// 256 is stored as 0
			header.put((byte) size).put((byte) size).put((byte) 0).put((byte) 0);
			header.putShort((short) 1).putShort((short) 32);
			header.putInt(image.length).putInt(header.capacity() + images.size());
			images.write(image);
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		out.write(header.array());
		images.writeTo(out);
		return out.toByteArray();
	}

	/** macOS format: PNGs, each labelled with a code for its size. */
	private static byte[] icns() throws IOException {
		String[] codes = {"ic07", "ic08", "ic09", "ic10", "ic11", "ic12"};
		int[] sizes = {128, 256, 512, 1024, 32, 64};
		ByteArrayOutputStream images = new ByteArrayOutputStream();
		for (int i = 0; i < codes.length; i++) {
			byte[] image = png(sizes[i]);
			images.write(codes[i].getBytes());
			images.write(ByteBuffer.allocate(4).putInt(image.length + 8).array());
			images.write(image);
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		out.write("icns".getBytes());
		out.write(ByteBuffer.allocate(4).putInt(images.size() + 8).array());
		images.writeTo(out);
		return out.toByteArray();
	}
}
