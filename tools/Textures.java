import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

public final class Textures {

    private Textures() {
    }

    /**
     * Симметричная пиксельная грань куба: рисунок строится на четверти 8×8
     * и зеркалится по обеим осям. Каждый «пиксель» получает выпуклую
     * светотень (светло сверху-слева, темнее снизу-справа), поэтому
     * поверхность выглядит объёмной, а не гладкой.
     */
    public static BufferedImage blockFace(ArtData.Palette p, String key) {
        int seed = Math.abs(key.hashCode()) % 4096;
        Color deep = lerp(p.base, p.dark, 0.66);
        Color dark = lerp(p.base, p.dark, 0.36);
        Color mid = lerp(p.base, p.light, 0.24);
        Color light = lerp(p.base, p.light, 0.55);
        Color highlight = lerp(p.light, Color.WHITE, 0.32);
        Color shadow = lerp(p.base, p.dark, 0.82);

        int[][] height = new int[16][16];
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                double value = noise(x / 2, y / 2, seed) * 0.64
                        + noise(x, y, seed + 13) * 0.36;
                height[y][x] = value < 0.18 ? 0 : value < 0.40 ? 1 : value < 0.68 ? 2 : value < 0.88 ? 3 : 4;
            }
        }
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                height[y][x] = height[Math.min(y, 15 - y)][Math.min(x, 15 - x)];
            }
        }

        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int level = height[y][x];
                Color color = switch (level) {
                    case 0 -> deep;
                    case 1 -> dark;
                    case 3 -> mid;
                    case 4 -> light;
                    default -> p.base;
                };

                // Симметричный рельеф: вершины пикселей светлеют,
                // впадины темнеют — одинаково с обеих сторон.
                int lowest = 4;
                int highest = 0;
                if (x > 0) {
                    lowest = Math.min(lowest, height[y][x - 1]);
                    highest = Math.max(highest, height[y][x - 1]);
                }
                if (x < 15) {
                    lowest = Math.min(lowest, height[y][x + 1]);
                    highest = Math.max(highest, height[y][x + 1]);
                }
                if (y > 0) {
                    lowest = Math.min(lowest, height[y - 1][x]);
                    highest = Math.max(highest, height[y - 1][x]);
                }
                if (y < 15) {
                    lowest = Math.min(lowest, height[y + 1][x]);
                    highest = Math.max(highest, height[y + 1][x]);
                }

                int peak = level - lowest;
                int pit = highest - level;
                if (peak > 0 && pit == 0) {
                    color = lerp(color, highlight, Math.min(1.0, peak * 0.30));
                } else if (pit > 0 && peak == 0) {
                    color = lerp(color, shadow, Math.min(1.0, pit * 0.34));
                }

                image.setRGB(x, y, color.getRGB());
            }
        }

        // Блёстки — ровно на тех пикселях, которые будут выпирать в модели.
        Color glint = lerp(p.accent, Color.WHITE, 0.58);
        for (int[] spark : sparkPixels(key)) {
            for (int mx = 0; mx < 2; mx++) {
                for (int my = 0; my < 2; my++) {
                    int x = mx == 0 ? spark[0] : 15 - spark[0];
                    int y = my == 0 ? spark[1] : 15 - spark[1];
                    int dir = mx == 0 ? 1 : -1;
                    px(image, x, y, p.accent);
                    px(image, x + dir, y, glint);
                }
            }
        }
        return image;
    }

    /**
     * Две позиции блёсток в четверти 8×8. По ним строится симметричный
     * рисунок текстуры и выпирающие «пиксели» модели.
     */
    public static int[][] sparkPixels(String key) {
        int seed = Math.abs(key.hashCode()) % 4096;
        java.util.Random random = new java.util.Random(seed * 0x9E3779B97F4A7C15L + 5);
        int[][] candidates = {{2, 2}, {5, 2}, {2, 5}, {5, 5}, {3, 4}, {4, 3}};
        int first = random.nextInt(candidates.length);
        java.util.List<int[]> far = new java.util.ArrayList<>();
        for (int i = 0; i < candidates.length; i++) {
            if (i == first) {
                continue;
            }
            int distance = Math.abs(candidates[i][0] - candidates[first][0])
                    + Math.abs(candidates[i][1] - candidates[first][1]);
            if (distance >= 3) {
                far.add(candidates[i]);
            }
        }
        int[] second = far.get(random.nextInt(far.size()));
        return new int[][]{candidates[first], second};
    }

    public static BufferedImage core(ArtData.Palette p) {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double distance = Math.hypot(x - 7.5, y - 7.5) / 10.5;
                Color color = lerp(p.light, p.base, clamp(distance * 1.15));
                color = lerp(color, p.dark, clamp((x * 0.4 + (15 - y) * 0.6) / 20.0) * 0.35);

                if ((x * 3 + y * 5 + 7) % 11 == 0) {
                    color = lerp(color, p.light, 0.28);
                }
                if ((x * 5 - y * 3 + 32) % 13 == 0) {
                    color = lerp(color, p.dark, 0.30);
                }

                double noise = noise(x, y, 11);
                if (noise > 0.965) {
                    color = p.light;
                } else if (noise < 0.032) {
                    color = p.dark;
                }
                image.setRGB(x, y, color.getRGB());
            }
        }
        return image;
    }

    public static BufferedImage trim(ArtData.Palette p) {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double band = 0.5 + 0.5 * Math.sin(x * 0.9 + y * 0.28);
                Color color = lerp(p.metalDark, p.metal, band);
                color = lerp(color, p.metalLight, Math.pow(1.0 - Math.abs(y - 3.0) / 3.0, 3.0) * 0.55);
                if (y == 2 || y == 13) {
                    color = lerp(color, p.metalLight, 0.45);
                }
                if ((x + y * 2) % 9 == 0) {
                    color = lerp(color, p.metalLight, 0.22);
                }
                double noise = noise(x, y, 37);
                if (noise > 0.97) {
                    color = lerp(color, p.metalLight, 0.7);
                }
                image.setRGB(x, y, color.getRGB());
            }
        }
        return image;
    }

    public static BufferedImage glow(ArtData.Palette p) {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double distance = Math.hypot(x - 7.5, y - 7.5);
                Color color = lerp(p.dark, p.accent, clamp(1.0 - distance / 9.5));
                color = lerp(color, p.glow, Math.pow(clamp(1.0 - distance / 6.5), 2.0));
                double noise = noise(x, y, 73);
                if (noise > 0.98) {
                    color = Color.WHITE;
                }
                image.setRGB(x, y, color.getRGB());
            }
        }
        return image;
    }

    /** Своя пиксельная иконка тотема — запасной вариант для превью. */
    public static BufferedImage fallbackTotem() {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Color gold = new Color(0xE8B33C);
        Color goldLight = new Color(0xFFE08A);
        Color goldDark = new Color(0x8A5A12);
        Color gem = new Color(0x49E0B0);
        Color gemLight = new Color(0xC8FFF0);
        Color ink = new Color(0x2A1A05);

        rect(image, 5, 1, 11, 2, goldLight);
        rect(image, 4, 2, 12, 6, gold);
        rect(image, 5, 6, 11, 11, gold);
        rect(image, 1, 7, 4, 9, gold);
        rect(image, 12, 7, 15, 9, gold);
        rect(image, 5, 11, 7, 14, gold);
        rect(image, 9, 11, 11, 14, gold);
        rect(image, 7, 7, 9, 10, gem);
        rect(image, 7, 7, 8, 7, gemLight);
        px(image, 6, 4, ink);
        px(image, 10, 4, ink);
        rect(image, 5, 1, 11, 1, goldDark);
        rect(image, 4, 6, 12, 6, goldDark);
        px(image, 4, 2, goldLight);
        px(image, 11, 2, goldLight);
        return image;
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, Color color) {
        for (int y = y1; y <= y2; y++) {
            for (int x = x1; x <= x2; x++) {
                px(image, x, y, color);
            }
        }
    }

    private static void px(BufferedImage image, int x, int y, Color color) {
        if (x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()) {
            image.setRGB(x, y, color.getRGB());
        }
    }

    public static BufferedImage packIcon(ArtData.Palette p) {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x0B1322), 0, 64, new Color(0x05080F)));
        g.fillRect(0, 0, 64, 64);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(32, 31), 28,
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(255, 255, 255, 90), alpha(p.accent, 120), alpha(p.accent, 0)}));
        g.fillOval(2, 1, 60, 60);

        BufferedImage orb = core(p);
        g.drawImage(orb, 12, 12, 40, 40, null);
        g.setColor(alpha(p.metalLight, 200));
        g.setStroke(new java.awt.BasicStroke(2.2f));
        g.drawOval(11, 11, 42, 42);
        g.drawOval(17, 17, 30, 30);
        g.setColor(alpha(p.glow, 230));
        g.fillOval(27, 8, 10, 10);
        g.dispose();
        return image;
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), clamp(alpha, 0, 255));
    }

    public static Color lerp(Color from, Color to, double t) {
        double value = clamp(t, 0.0, 1.0);
        int red = (int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * value);
        int green = (int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * value);
        int blue = (int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * value);
        return new Color(clamp(red, 0, 255), clamp(green, 0, 255), clamp(blue, 0, 255));
    }

    public static double clamp(double value) {
        return clamp(value, 0.0, 1.0);
    }

    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double noise(int x, int y, int seed) {
        int hash = x * 374761393 + y * 668265263 + seed * 1442695041;
        hash = (hash ^ (hash >>> 13)) * 1274126177;
        hash ^= hash >>> 16;
        return (hash & 0x7fffffff) / (double) 0x7fffffff;
    }
}
