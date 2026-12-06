import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public final class Ascii {
    private static final String RAMP = " .:-=+*#%@";

    public static void main(String[] args) throws Exception {
        String path = args[0];
        int cols = args.length > 1 ? Integer.parseInt(args[1]) : 56;
        int rows = args.length > 2 ? Integer.parseInt(args[2]) : 44;
        BufferedImage image = ImageIO.read(new File(path));
        int x1 = (int) (image.getWidth() * 0.045);
        int y1 = (int) (image.getHeight() * 0.025);
        int x2 = (int) (image.getWidth() * 0.955);
        int y2 = (int) (image.getHeight() * 0.745);
        StringBuilder lum = new StringBuilder();
        StringBuilder hue = new StringBuilder();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int sx1 = x1 + (x2 - x1) * col / cols;
                int sx2 = x1 + (x2 - x1) * (col + 1) / cols;
                int sy1 = y1 + (y2 - y1) * row / rows;
                int sy2 = y1 + (y2 - y1) * (row + 1) / rows;
                long sr = 0, sg = 0, sb = 0, n = 0;
                for (int y = sy1; y < sy2; y++) {
                    for (int x = sx1; x < sx2; x++) {
                        int c = image.getRGB(x, y);
                        sr += (c >> 16) & 255;
                        sg += (c >> 8) & 255;
                        sb += c & 255;
                        n++;
                    }
                }
                if (n == 0) {
                    n = 1;
                }
                int r = (int) (sr / n), g = (int) (sg / n), b = (int) (sb / n);
                double l = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0;
                int index = (int) Math.round(l * (RAMP.length() - 1));
                lum.append(RAMP.charAt(index));
                hue.append(hueChar(r, g, b, l));
            }
            lum.append('\n');
            hue.append('\n');
        }
        System.out.println("LUMINANCE");
        System.out.println(lum);
        System.out.println("HUE: B blue, P purple, R red, G green, Y gold, C cyan, W white, . dark");
        System.out.println(hue);
    }

    private static char hueChar(int r, int g, int b, double l) {
        if (l < 0.10) {
            return '.';
        }
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        int delta = max - min;
        if (delta < 22) {
            return l > 0.6 ? 'W' : 'w';
        }
        double h;
        if (max == r) {
            h = 60 * ((g - b) / (double) delta);
        } else if (max == g) {
            h = 60 * (2 + (b - r) / (double) delta);
        } else {
            h = 60 * (4 + (r - g) / (double) delta);
        }
        if (h < 0) {
            h += 360;
        }
        if (h < 20 || h >= 340) return r > 200 ? 'R' : 'r';
        if (h < 45) return 'O';
        if (h < 70) return 'Y';
        if (h < 150) return 'G';
        if (h < 200) return 'C';
        if (h < 250) return 'B';
        if (h < 290) return 'P';
        return 'M';
    }
}
