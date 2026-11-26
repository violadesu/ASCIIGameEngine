import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Converts Unscii-16 (Public Domain / CC-0) hex bitmaps into a standard CP437
 * atlas: a 16x16 grid of 8x16 glyphs, 128x256 px, transparent background.
 *
 * Usage: java GenCp437.java unscii-16.hex out.png
 */
public class GenCp437 {

    private static final int TILE_W = 8;
    private static final int TILE_H = 16;
    private static final int COLS = 16;

    public static void main(String[] args) throws Exception {
        Map<Integer, int[]> glyphs = loadHex(Path.of(args[0]));

        BufferedImage img = new BufferedImage(COLS * TILE_W, COLS * TILE_H, BufferedImage.TYPE_INT_ARGB);
        Charset ibm437 = Charset.forName("IBM437");
        int filled = 0;

        for (int index = 0; index < 256; index++) {
            String decoded = new String(new byte[]{(byte) index}, ibm437);
            if (decoded.length() != 1) {
                continue;
            }
            int[] bitmap = glyphs.get((int) decoded.charAt(0));
            if (bitmap == null) {
                continue;
            }
            int ox = (index % COLS) * TILE_W;
            int oy = (index / COLS) * TILE_H;
            for (int row = 0; row < TILE_H; row++) {
                int bits = bitmap[row];
                for (int col = 0; col < TILE_W; col++) {
                    if ((bits & (0x80 >>> col)) != 0) {
                        img.setRGB(ox + col, oy + row, 0xFFFFFFFF);
                    }
                }
            }
            filled++;
        }

        ImageIO.write(img, "png", new File(args[1]));
        System.out.println("wrote " + args[1] + " with " + filled + " glyphs");
    }

    private static Map<Integer, int[]> loadHex(Path path) throws Exception {
        Map<Integer, int[]> map = new HashMap<>();
        for (String line : Files.readAllLines(path)) {
            int colon = line.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            int codepoint;
            try {
                codepoint = Integer.parseInt(line.substring(0, colon).trim(), 16);
            } catch (NumberFormatException e) {
                continue;
            }
            String hex = line.substring(colon + 1).trim();
            int rows = hex.length() / 2;
            int[] bitmap = new int[TILE_H];
            if (rows == TILE_H) {
                for (int r = 0; r < TILE_H; r++) {
                    bitmap[r] = Integer.parseInt(hex.substring(r * 2, r * 2 + 2), 16);
                }
            } else if (rows == 8) {
                // 8x8 glyph: double each row to fill the 8x16 cell.
                for (int r = 0; r < 8; r++) {
                    int value = Integer.parseInt(hex.substring(r * 2, r * 2 + 2), 16);
                    bitmap[r * 2] = value;
                    bitmap[r * 2 + 1] = value;
                }
            } else {
                continue;
            }
            map.put(codepoint, bitmap);
        }
        return map;
    }
}
