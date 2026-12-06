import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

public final class Previews {

    private static final int GRID_CELL_WIDTH = 340;
    private static final int GRID_CELL_HEIGHT = 430;
    private static final Color MINT = new Color(0x8FF5E0);
    private static final Color ROSE = new Color(0xFF9AA8);
    private static final Color MUTED = new Color(0x7E93A8);
    private static final Color TITLE = new Color(0xF2F8FF);
    private static final Color ENCHANT = new Color(0xC9A0FF);

    private Previews() {
    }

    public static BufferedImage card(ArtData.ArtSpec spec, BufferedImage render, int width, int height, int itemSize) {
        ArtData.Palette palette = spec.palette;
        Color accent = spec.sphere ? palette.accent : ENCHANT;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        RoundRectangle2D background = new RoundRectangle2D.Float(2, 2, width - 4, height - 4, 24, 24);
        g.setPaint(new GradientPaint(0, 0, new Color(0x0D1626), 0, height, new Color(0x05080F)));
        g.fill(background);

        g.setPaint(new RadialGradientPaint(new Point2D.Float(width * 0.5f, height * 0.32f),
                width * 0.65f, new float[]{0f, 1f},
                new Color[]{Textures.alpha(accent, 46), Textures.alpha(accent, 0)}));
        g.fill(background);

        int itemX = (width - itemSize) / 2;
        int itemY = 12;
        double glowRadius = itemSize * 0.55;
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(width * 0.5f, itemY + itemSize * 0.5f),
                (float) glowRadius,
                new float[]{0f, 0.55f, 1f},
                new Color[]{Textures.alpha(accent, 115), Textures.alpha(accent, 30), Textures.alpha(accent, 0)}));
        g.fill(new Ellipse2D.Float(width * 0.5f - (float) glowRadius, itemY + itemSize * 0.5f - (float) glowRadius,
                (float) glowRadius * 2, (float) glowRadius * 2));

        g.drawImage(render, itemX, itemY, itemSize, itemSize, null);

        g.setStroke(new BasicStroke(1.6f));
        g.setColor(Textures.alpha(accent, 95));
        g.draw(background);

        int titleY = itemY + itemSize + (height > 500 ? 42 : 34);
        g.setFont(new Font("Segoe UI", Font.BOLD, height > 500 ? 27 : 20));
        drawCentered(g, spec.title, width / 2, titleY, TITLE);

        int lineY = titleY + 8;
        g.setColor(Textures.alpha(accent, 160));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(width / 2 - 28, lineY, width / 2 + 28, lineY);

        int effectsTop = lineY + (height > 500 ? 32 : 26);
        int lineHeight = height > 500 ? 25 : 18;
        int effectsFont = height > 500 ? 17 : 13;
        for (int i = 0; i < spec.effects.size(); i++) {
            String line = spec.effects.get(i);
            g.setFont(new Font("Segoe UI", Font.PLAIN, effectsFont));
            Color color = line.startsWith("−") || line.startsWith("-") ? ROSE : MINT;
            drawCentered(g, line, width / 2, effectsTop + i * lineHeight, color);
        }

        int subtitleY = height - (height > 500 ? 22 : 16);
        g.setFont(new Font("Segoe UI", Font.PLAIN, height > 500 ? 13 : 11));
        drawCentered(g, spec.subtitle(), width / 2, subtitleY, MUTED);

        g.dispose();
        return image;
    }

    /**
     * Превью ванильного тотема: пиксельный спрайт, увеличенный без сглаживания,
     * с диагональным сиянием чар.
     */
    public static BufferedImage totem(BufferedImage sprite, int size) {
        int target = (int) Math.round(size * 0.58);
        BufferedImage scaled = new BufferedImage(target, target, BufferedImage.TYPE_INT_ARGB);
        Graphics2D sg = scaled.createGraphics();
        sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        sg.drawImage(sprite, 0, 0, target, target, null);
        sg.dispose();

        for (int y = 0; y < target; y++) {
            for (int x = 0; x < target; x++) {
                int argb = scaled.getRGB(x, y);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha == 0) {
                    continue;
                }
                Color base = new Color(argb, true);
                Color result = base;
                double stripe = 0.5 + 0.5 * Math.sin((x + y) * 0.085);
                if (stripe > 0.74) {
                    double k = (stripe - 0.74) / 0.26;
                    result = Textures.lerp(base, ENCHANT, k * 0.55);
                }
                if ((x * 7 + y * 13) % 179 == 0) {
                    result = Textures.lerp(result, Color.WHITE, 0.85);
                }
                scaled.setRGB(x, y, (alpha << 24) | (result.getRGB() & 0xFFFFFF));
            }
        }

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(scaled, (size - target) / 2, (size - target) / 2, null);
        g.dispose();
        return image;
    }

    public static BufferedImage grid(String title, String subtitle, List<ArtData.ArtSpec> specs,
                                     Map<String, BufferedImage> renders) {
        int columns = 4;
        int rows = 2;
        int gap = 16;
        int header = 86;
        int footer = 30;
        int width = columns * GRID_CELL_WIDTH + (columns + 1) * gap;
        int height = header + rows * GRID_CELL_HEIGHT + (rows - 1) * gap + footer;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        g.setPaint(new GradientPaint(0, 0, new Color(0x08101D), 0, height, new Color(0x03050A)));
        g.fillRect(0, 0, width, height);

        g.setPaint(new RadialGradientPaint(new Point2D.Float(width * 0.5f, 20), width * 0.45f,
                new float[]{0f, 1f},
                new Color[]{new Color(0x1B3A5A), new Color(0x08101D)}));
        g.fillRect(0, 0, width, header);

        g.setFont(new Font("Segoe UI", Font.BOLD, 32));
        FontMetrics metrics = g.getFontMetrics();
        int titleX = (width - metrics.stringWidth(title)) / 2;
        g.setPaint(new GradientPaint(titleX, 16, new Color(0x7FE7FF), titleX + metrics.stringWidth(title), 52, new Color(0xC9A227)));
        g.drawString(title, titleX, 48);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        drawCentered(g, subtitle, width / 2, 70, MUTED);

        for (int index = 0; index < specs.size(); index++) {
            ArtData.ArtSpec spec = specs.get(index);
            BufferedImage render = renders.get(spec.id);
            int column = index % columns;
            int row = index / columns;
            int x = gap + column * (GRID_CELL_WIDTH + gap);
            int y = header + row * (GRID_CELL_HEIGHT + gap);
            BufferedImage cell = card(spec, render, GRID_CELL_WIDTH, GRID_CELL_HEIGHT, 300);
            g.drawImage(cell, x, y, null);
        }

        g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        drawCentered(g, "AnarchyArtifacts · Paper 1.21.11 · формат ресурспака 75", width / 2, height - 10, new Color(0x53687C));

        g.dispose();
        return image;
    }

    public static BufferedImage combine(BufferedImage top, BufferedImage bottom) {
        int width = Math.max(top.getWidth(), bottom.getWidth());
        int height = top.getHeight() + bottom.getHeight() + 20;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setPaint(new Color(0x03050A));
        g.fillRect(0, 0, width, height);
        g.drawImage(top, (width - top.getWidth()) / 2, 0, null);
        g.drawImage(bottom, (width - bottom.getWidth()) / 2, top.getHeight() + 20, null);
        g.dispose();
        return image;
    }

    public static String html(List<ArtData.ArtSpec> specs, ArtData.ArtSpec extra) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!doctype html>\n<html lang=\"ru\">\n<head>\n<meta charset=\"utf-8\">\n");
        sb.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n");
        sb.append("<title>AnarchyArtifacts — сферы и талисманы</title>\n<style>\n");
        sb.append(":root{color-scheme:dark}*{box-sizing:border-box}");
        sb.append("body{margin:0;background:radial-gradient(1200px 700px at 50% -10%,#12263f 0%,#05080f 55%,#020307 100%);");
        sb.append("color:#dbe7f3;font-family:'Segoe UI',system-ui,sans-serif;padding:36px 22px 64px}");
        sb.append("h1{font-size:42px;margin:0 0 8px;text-align:center;background:linear-gradient(90deg,#7fe7ff,#a78bfa,#ffd166);");
        sb.append("-webkit-background-clip:text;background-clip:text;color:transparent;letter-spacing:.5px}");
        sb.append(".lead{text-align:center;color:#7e93a8;margin:0 auto 34px;max-width:820px;line-height:1.55}");
        sb.append("h2{font-size:26px;margin:38px 0 18px;text-align:center;color:#f2f8ff}");
        sb.append("h2 span{color:#7fe7ff}");
        sb.append(".grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(290px,1fr));gap:18px;max-width:1480px;margin:0 auto}");
        sb.append(".card{background:linear-gradient(180deg,rgba(17,29,47,.95),rgba(5,8,15,.98));border:1px solid rgba(127,231,255,.16);");
        sb.append("border-radius:20px;padding:14px 16px 18px;box-shadow:0 18px 50px rgba(0,0,0,.35);transition:.2s}");
        sb.append(".card:hover{transform:translateY(-3px);border-color:rgba(127,231,255,.4)}");
        sb.append(".card img{width:100%;aspect-ratio:1;display:block;border-radius:14px;background:radial-gradient(circle at 50% 40%,#0c1a2c,#04070d)}");
        sb.append(".card h3{margin:12px 0 8px;font-size:19px;text-align:center}");
        sb.append(".eff{list-style:none;padding:0;margin:0 0 10px;display:flex;flex-wrap:wrap;gap:6px;justify-content:center}");
        sb.append(".eff li{font-size:12px;padding:4px 9px;border-radius:999px;background:rgba(94,234,212,.12);color:#8ff5e0;border:1px solid rgba(94,234,212,.22)}");
        sb.append(".eff li.neg{background:rgba(255,138,155,.1);color:#ff9aa8;border-color:rgba(255,138,155,.25)}");
        sb.append(".desc{font-size:12.5px;line-height:1.5;color:#7e93a8;text-align:center;margin:8px 0 0;min-height:38px}");
        sb.append(".pill{display:inline-block;font-size:11px;color:#b9c9da;background:rgba(255,255,255,.06);border-radius:999px;padding:3px 9px;margin-top:8px}");
        sb.append("</style>\n</head>\n<body>\n");
        sb.append("<h1>AnarchyArtifacts</h1>\n");
        sb.append("<p class=\"lead\">Восемь сфер и восемь талисманов с собственными 3D-моделями, пиксельными текстурами и пассивными эффектами. ");
        sb.append("Сферы работают из инвентаря, талисманы — из руки или второй руки и сохраняют функцию тотема.</p>\n");

        appendSection(sb, "Сферы", specs, true);
        appendSection(sb, "Талисманы", specs, false);
        if (extra != null) {
            sb.append("<h2><span>✦</span> Материал</h2>\n<div class=\"grid\">\n");
            appendCard(sb, extra);
            sb.append("</div>\n");
        }

        sb.append("<p class=\"lead\" style=\"margin-top:38px\">Модели сфер и текстуры нарисованы специально для этого набора. ");
        sb.append("Талисманы в игре — ванильный тотем бессмертия с сиянием чар. ");
        sb.append("Ресурспак: <b>AnarchyArtifacts-resourcepack.zip</b>, формат 75 (Paper 1.21.11).</p>\n");
        sb.append("</body>\n</html>\n");
        return sb.toString();
    }

    private static void appendSection(StringBuilder sb, String title, List<ArtData.ArtSpec> specs, boolean sphere) {
        sb.append("<h2>").append(title.startsWith("Сфер") ? "<span>◆</span> " : "<span>✧</span> ")
                .append(title).append("</h2>\n<div class=\"grid\">\n");
        for (ArtData.ArtSpec spec : specs) {
            if (spec.sphere != sphere) {
                continue;
            }
            appendCard(sb, spec);
        }
        sb.append("</div>\n");
    }

    private static void appendCard(StringBuilder sb, ArtData.ArtSpec spec) {
        sb.append("<article class=\"card\">\n");
        sb.append("<img src=\"render_").append(spec.id).append(".png\" alt=\"")
                .append(html(spec.title)).append("\">\n");
        sb.append("<h3>").append(html(spec.title)).append("</h3>\n");
        sb.append("<ul class=\"eff\">\n");
        for (String effect : spec.effects) {
            boolean negative = effect.startsWith("−") || effect.startsWith("-");
            sb.append("<li").append(negative ? " class=\"neg\"" : "").append(">")
                    .append(html(effect)).append("</li>\n");
        }
        sb.append("</ul>\n<p class=\"desc\">").append(html(spec.description)).append("</p>\n");
        sb.append("<div style=\"text-align:center\"><span class=\"pill\">").append(html(spec.subtitle())).append("</span></div>\n");
        sb.append("</article>\n");
    }

    private static String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static void drawCentered(Graphics2D g, String text, int centerX, int baselineY, Color color) {
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(color);
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baselineY);
    }
}
