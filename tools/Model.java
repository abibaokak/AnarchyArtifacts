import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class Model {

    public static final String NS = "anarchyartifacts";
    public static final String[] FACE_NAMES = {"down", "up", "north", "south", "west", "east"};

    private Model() {
    }

    public static final class Element {
        public final double x1;
        public final double y1;
        public final double z1;
        public final double x2;
        public final double y2;
        public final double z2;
        public final String tex;
        public final Map<String, double[]> uvByFace = new LinkedHashMap<>();
        public String axis;
        public double angle;
        public double ox;
        public double oy;
        public double oz;

        private Element(double x1, double y1, double z1, double x2, double y2, double z2, String tex) {
            this.x1 = Math.min(x1, x2);
            this.y1 = Math.min(y1, y2);
            this.z1 = Math.min(z1, z2);
            this.x2 = Math.max(x1, x2);
            this.y2 = Math.max(y1, y2);
            this.z2 = Math.max(z1, z2);
            this.tex = tex;
        }

        public String textureFor(String face) {
            return tex;
        }

        public double[] uvFor(String face) {
            return uvByFace.get(face);
        }

        public Element uv(double u1, double v1, double u2, double v2) {
            double[] rect = {u1, v1, u2, v2};
            for (String face : FACE_NAMES) {
                uvByFace.put(face, rect);
            }
            return this;
        }

        public String toJson() {
            StringBuilder sb = new StringBuilder(256);
            sb.append("    {\"from\":[").append(fmt(x1)).append(',').append(fmt(y1)).append(',').append(fmt(z1));
            sb.append("],\"to\":[").append(fmt(x2)).append(',').append(fmt(y2)).append(',').append(fmt(z2));
            sb.append("],\"faces\":{");
            for (int i = 0; i < FACE_NAMES.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                double[] uv = uvByFace.get(FACE_NAMES[i]);
                if (uv == null) {
                    uv = new double[]{0, 0, 16, 16};
                }
                sb.append('"').append(FACE_NAMES[i]).append("\":{\"texture\":\"#")
                        .append(tex).append("\",\"uv\":[")
                        .append(fmt(uv[0])).append(',').append(fmt(uv[1])).append(',')
                        .append(fmt(uv[2])).append(',').append(fmt(uv[3])).append("]}");
            }
            sb.append("}}");
            return sb.toString();
        }
    }

    public static final class ModelDef {
        public final String id;
        public final List<Element> elements = new ArrayList<>();
        public final Map<String, String> textures = new LinkedHashMap<>();

        public ModelDef(String id) {
            this.id = id;
        }

        public ModelDef add(Element element) {
            elements.add(element);
            return this;
        }

        public ModelDef texture(String key, String value) {
            textures.put(key, value);
            return this;
        }

        public String toJson(boolean sphere) {
            StringBuilder sb = new StringBuilder(elements.size() * 360 + 800);
            sb.append("{\n  \"textures\": {\n");
            int i = 0;
            for (Map.Entry<String, String> entry : textures.entrySet()) {
                sb.append("    \"").append(entry.getKey()).append("\": \"")
                        .append(entry.getValue()).append('"');
                if (++i < textures.size()) {
                    sb.append(',');
                }
                sb.append('\n');
            }
            sb.append("  },\n");
            if (sphere) {
                // Как у блока: каждая грань освещается по своей нормали.
                sb.append("  \"gui_light\": \"side\",\n");
            }
            sb.append(displayJson(sphere));
            sb.append("  \"elements\": [\n");
            for (int index = 0; index < elements.size(); index++) {
                sb.append(elements.get(index).toJson());
                if (index + 1 < elements.size()) {
                    sb.append(',');
                }
                sb.append('\n');
            }
            sb.append("  ]\n}\n");
            return sb.toString();
        }
    }

    private static String displayJson(boolean sphere) {
        if (sphere) {
            // Кубик 0..16 с выступами до -1..17: берём ванильные трансформации
            // блока-предмета и чуть уменьшаем, чтобы все выступы влезали в слот
            // и сфера держалась в руке как обычный блок.
            return "  \"display\": {\n"
                    + "    \"gui\": {\"rotation\": [30, 225, 0], \"translation\": [0, 0, 0], \"scale\": [0.55, 0.55, 0.55]},\n"
                    + "    \"ground\": {\"rotation\": [0, 0, 0], \"translation\": [0, 3, 0], \"scale\": [0.22, 0.22, 0.22]},\n"
                    + "    \"fixed\": {\"rotation\": [0, 0, 0], \"translation\": [0, 0, 0], \"scale\": [0.45, 0.45, 0.45]},\n"
                    + "    \"thirdperson_righthand\": {\"rotation\": [75, 45, 0], \"translation\": [0, 2.5, 0], \"scale\": [0.33, 0.33, 0.33]},\n"
                    + "    \"firstperson_righthand\": {\"rotation\": [0, 45, 0], \"translation\": [0, 0, 0], \"scale\": [0.355, 0.355, 0.355]},\n"
                    + "    \"firstperson_lefthand\": {\"rotation\": [0, 225, 0], \"translation\": [0, 0, 0], \"scale\": [0.355, 0.355, 0.355]},\n"
                    + "    \"head\": {\"rotation\": [0, 180, 0], \"translation\": [0, 0, 0], \"scale\": [0.89, 0.89, 0.89]}\n"
                    + "  },\n";
        }
        return "  \"display\": {\n"
                + "    \"gui\": {\"rotation\": [30, 225, 0], \"translation\": [0, 0, 0], \"scale\": [0.92, 0.92, 0.92]},\n"
                + "    \"ground\": {\"rotation\": [0, 0, 0], \"translation\": [0, 3, 0], \"scale\": [0.70, 0.70, 0.70]},\n"
                + "    \"fixed\": {\"rotation\": [0, 180, 0], \"translation\": [0, 0, 0], \"scale\": [1.00, 1.00, 1.00]},\n"
                + "    \"thirdperson_righthand\": {\"rotation\": [0, 0, 0], \"translation\": [0, 2, 1], \"scale\": [0.72, 0.72, 0.72]},\n"
                + "    \"firstperson_righthand\": {\"rotation\": [0, 45, 0], \"translation\": [0, 2, 0], \"scale\": [0.62, 0.62, 0.62]},\n"
                + "    \"head\": {\"rotation\": [0, 180, 0], \"translation\": [0, 8, 0], \"scale\": [1.00, 1.00, 1.00]}\n"
                + "  },\n";
    }

    public static Element box(double x1, double y1, double z1, double x2, double y2, double z2, String tex) {
        return new Element(x1, y1, z1, x2, y2, z2, tex);
    }

    /**
     * Сфера — куб 16×16×16 с симметричной пиксельной текстурой и
     * выпирающими «пикселями» (2×2 блока над блёстками). Без рамок,
     * эмблем и наложений: объём даёт сама рельефная поверхность.
     */
    public static ModelDef buildSphere(ArtData.ArtSpec spec) {
        ModelDef model = new ModelDef(spec.id);
        String texture = NS + ":item/" + spec.id + "_block";
        model.texture("particle", texture);
        model.texture("block", texture);
        // 0..16 — как у блока. Item-рендер сам центрирует модель,
        // поэтому центр куба должен быть в (8, 8, 8), а не в (0, 0, 0).
        model.add(box(0, 0, 0, 16, 16, 16, "block"));

        for (int[] spark : Textures.sparkPixels(spec.key)) {
            for (int mx = 0; mx < 2; mx++) {
                for (int my = 0; my < 2; my++) {
                    int px = mx == 0 ? spark[0] : 14 - spark[0];
                    int py = my == 0 ? spark[1] : 14 - spark[1];
                    addRaisedPixel(model, px, py);
                }
            }
        }
        return model;
    }

    /** Выпирающий «пиксель» 2×2 на каждой из шести граней куба. */
    private static void addRaisedPixel(ModelDef model, int px, int py) {
        double a = px;
        double b = px + 2;
        double c = py;
        double d = py + 2;
        double bottom = 14 - py;
        double top = 16 - py;

        model.add(nub(a, 16, c, b, 17, d, px, py));         // вверх
        model.add(nub(a, -1, c, b, 0, d, px, py));          // вниз
        model.add(nub(a, bottom, -1, b, top, 0, px, py));   // север
        model.add(nub(a, bottom, 16, b, top, 17, px, py));  // юг
        model.add(nub(-1, bottom, a, 0, top, b, px, py));   // запад
        model.add(nub(16, bottom, a, 17, top, b, px, py));  // восток
    }

    private static Element nub(double x1, double y1, double z1, double x2, double y2, double z2,
                               int px, int py) {
        return box(x1, y1, z1, x2, y2, z2, "block").uv(px, py, px + 2, py + 2);
    }

    public static ModelDef buildShard() {
        ModelDef model = new ModelDef("end_shard");
        model.texture("particle", NS + ":item/end_shard_core");
        model.texture("core", NS + ":item/end_shard_core");
        model.texture("trim", NS + ":item/end_shard_trim");
        model.texture("glow", NS + ":item/end_shard_glow");
        // Тоже 0..16: центр модели — (8, 8, 8), как требует item-рендер.
        model.add(box(7.1, 3.4, 7.1, 8.9, 12.6, 8.9, "core"));
        model.add(box(6.7, 11.8, 6.7, 9.3, 14.2, 9.3, "glow"));
        model.add(box(6.9, 2.0, 6.9, 9.1, 4.0, 9.1, "trim"));
        return model;
    }

    public static String fmt(double value) {
        if (Math.abs(value) < 0.00005) {
            return "0";
        }
        String text = String.format(Locale.ROOT, "%.4f", value);
        while (text.contains(".") && text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
        }
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }
}
