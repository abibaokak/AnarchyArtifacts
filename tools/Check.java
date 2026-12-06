import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public final class Check {

    private static final String[] SPHERES = {
            "sphere_guardian", "sphere_emperor", "sphere_seeker", "sphere_hunter",
            "sphere_keeper", "sphere_anarch", "sphere_curator", "sphere_warden"
    };

    public static void main(String[] args) throws Exception {
        File dir = new File(args[0]);
        BufferedImage first = null;
        for (String id : SPHERES) {
            BufferedImage image = ImageIO.read(new File(dir, id + "_block.png"));
            if (image == null) {
                System.out.println(id + ": MISSING");
                continue;
            }
            if (first == null) {
                first = image;
            }
            long diff = 0;
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    if (first.getRGB(x, y) != image.getRGB(x, y)) {
                        diff++;
                    }
                }
            }
            System.out.printf("%-22s %dx%d unique=%d/256%n",
                    id, image.getWidth(), image.getHeight(), diff);
        }
        System.out.println();
        for (int i = 1; i < args.length; i++) {
            File file = new File(args[i]);
            if (file.isFile()) {
                silhouette(file);
            }
        }
    }

    private static void silhouette(File file) throws Exception {
        BufferedImage image = ImageIO.read(file);
        int minX = image.getWidth();
        int minY = image.getHeight();
        int maxX = -1;
        int maxY = -1;
        long opaque = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int alpha = (image.getRGB(x, y) >>> 24) & 0xFF;
                if (alpha > 8) {
                    opaque++;
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        int width = maxX - minX + 1;
        int height = maxY - minY + 1;
        long box = (long) width * height;
        System.out.printf("%-30s bbox=%4dx%-4d ratio=%.2f coverage=%.1f%% fill=%.2f%n",
                file.getName(), width, height, width / (double) height,
                opaque * 100.0 / (image.getWidth() * (double) image.getHeight()), opaque / (double) box);
    }
}
