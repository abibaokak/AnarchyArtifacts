import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public final class Analyze {
    public static void main(String[] args) throws Exception {
        for (String arg : args) {
            BufferedImage image = ImageIO.read(new File(arg));
            int x1 = 15;
            int y1 = 15;
            int x2 = Math.min(image.getWidth() - 15, image.getWidth());
            int y2 = Math.min(image.getHeight() - 120, image.getHeight());
            long edges = 0;
            long samples = 0;
            double sum = 0;
            int colors = 0;
            java.util.HashSet<Integer> unique = new java.util.HashSet<>();
            for (int y = y1; y < y2; y += 2) {
                for (int x = x1; x < x2; x += 2) {
                    int c = image.getRGB(x, y);
                    int r = image.getRGB(Math.min(x + 1, image.getWidth() - 1), y);
                    int d = image.getRGB(x, Math.min(y + 1, image.getHeight() - 1));
                    if (diff(c, r) + diff(c, d) > 90) {
                        edges++;
                    }
                    samples++;
                    sum += ((c >> 16) & 255) + ((c >> 8) & 255) + (c & 255);
                    if (unique.add(c)) {
                        colors++;
                    }
                }
            }
            System.out.printf("%-28s edges=%6d (%5.2f%%) colors=%6d mean=%.1f%n",
                    new File(arg).getName(), edges, edges * 100.0 / Math.max(1, samples), colors, sum / Math.max(1, samples * 3));
        }
    }

    private static int diff(int a, int b) {
        return Math.abs(((a >> 16) & 255) - ((b >> 16) & 255))
                + Math.abs(((a >> 8) & 255) - ((b >> 8) & 255))
                + Math.abs((a & 255) - (b & 255));
    }
}
