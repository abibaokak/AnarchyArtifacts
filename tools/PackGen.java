import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public final class PackGen {

    private static final Path BASE = Paths.get("AnarchyArtifacts").toAbsolutePath();
    private static final Path RESOURCE_PACK = BASE.resolve("resourcepack");
    private static final Path ASSETS = RESOURCE_PACK.resolve("assets").resolve(Model.NS);
    private static final Path PREVIEW = BASE.resolve("preview");

    public static void main(String[] args) throws Exception {
        deleteRecursive(ASSETS);
        clearPreview();
        Files.createDirectories(ASSETS.resolve("items"));
        Files.createDirectories(ASSETS.resolve("models").resolve("item"));
        Files.createDirectories(ASSETS.resolve("textures").resolve("item"));
        Files.createDirectories(PREVIEW);

        List<ArtData.ArtSpec> specs = ArtData.buildSpecs();
        ArtData.ArtSpec shard = ArtData.shardSpec();
        List<ArtData.ArtSpec> all = new ArrayList<>(specs);
        all.add(shard);

        Map<String, Map<String, BufferedImage>> textures = new LinkedHashMap<>();
        Map<String, Model.ModelDef> models = new LinkedHashMap<>();

        for (ArtData.ArtSpec spec : all) {
            Map<String, BufferedImage> textureSet = new LinkedHashMap<>();
            if (spec.sphere) {
                textureSet.put("block", Textures.blockFace(spec.palette, spec.key));
            } else {
                textureSet.put("core", Textures.core(spec.palette));
                textureSet.put("trim", Textures.trim(spec.palette));
                textureSet.put("glow", Textures.glow(spec.palette));
            }

            Model.ModelDef model;
            if (spec.id.equals("end_shard")) {
                model = Model.buildShard();
            } else if (spec.sphere) {
                model = Model.buildSphere(spec);
            } else {
                // Талисманы используют ванильную модель тотема + сияние чар.
                continue;
            }

            textures.put(spec.id, textureSet);
            for (Map.Entry<String, BufferedImage> entry : textureSet.entrySet()) {
                writePng(ASSETS.resolve("textures").resolve("item")
                        .resolve(spec.id + "_" + entry.getKey() + ".png"), entry.getValue());
            }
            models.put(spec.id, model);
            writeText(ASSETS.resolve("models").resolve("item").resolve(spec.id + ".json"), model.toJson(spec.sphere));
            writeText(ASSETS.resolve("items").resolve(spec.id + ".json"), itemDefinition(spec.id));
        }

        writeText(RESOURCE_PACK.resolve("pack.mcmeta"), packMeta());
        writePng(RESOURCE_PACK.resolve("pack.png"), Textures.packIcon(ArtData.GUARDIAN));

        BufferedImage totemSprite = loadTotemSprite();
        Map<String, BufferedImage> renders = new LinkedHashMap<>();
        for (ArtData.ArtSpec spec : all) {
            BufferedImage render;
            if (spec.sphere || spec.id.equals("end_shard")) {
                double yaw = 30.0;
                double pitch = 16.0;
                if (spec.id.equals("end_shard")) {
                    yaw = 30.0;
                    pitch = 15.0;
                }
                // 0.62 — с запасом вписываем куб 16×16 (с выступами до 18) в кадр.
                render = Renderer.render(new Renderer.ModelDefHolder(models.get(spec.id)),
                        textures.get(spec.id), 600, yaw, pitch, 0.62);
            } else {
                render = Previews.totem(totemSprite, 600);
            }
            renders.put(spec.id, render);
            writePng(PREVIEW.resolve("render_" + spec.id + ".png"), render);
            writePng(PREVIEW.resolve(spec.id + ".png"), Previews.card(spec, render, 500, 640, 460));
        }

        List<ArtData.ArtSpec> spheres = specs.stream().filter(spec -> spec.sphere).toList();
        List<ArtData.ArtSpec> talismans = specs.stream().filter(spec -> !spec.sphere).toList();

        BufferedImage spheresImage = Previews.grid("СФЕРЫ",
                "Восемь рельефных сфер · эффекты работают, когда предмет в руке", spheres, renders);
        BufferedImage talismansImage = Previews.grid("ТАЛИСМАНЫ",
                "Восемь тотемов бессмертия · ванильная модель с сиянием чар", talismans, renders);

        writePng(PREVIEW.resolve("spheres.png"), spheresImage);
        writePng(PREVIEW.resolve("talismans.png"), talismansImage);
        writePng(PREVIEW.resolve("all.png"), Previews.combine(spheresImage, talismansImage));
        writeText(PREVIEW.resolve("index.html"), Previews.html(specs, shard));

        Path zip = BASE.resolve("AnarchyArtifacts-resourcepack.zip");
        zipDirectory(RESOURCE_PACK, zip);

        System.out.println("AnarchyArtifacts: ресурспак собран.");
        System.out.println("  модели: " + models.size() + " (сфер: " + spheres.size()
                + ", осколок: 1; талисманы — ванильный тотем)");
        System.out.println("  элементы моделей: " + models.values().stream().mapToInt(model -> model.elements.size()).sum());
        System.out.println("  превью: " + PREVIEW.resolve("spheres.png"));
        System.out.println("  превью: " + PREVIEW.resolve("talismans.png"));
        System.out.println("  превью: " + PREVIEW.resolve("all.png"));
        System.out.println("  галерея: " + PREVIEW.resolve("index.html"));
        System.out.println("  архив: " + zip);
    }

    private static BufferedImage loadTotemSprite() {
        String appData = System.getenv("APPDATA");
        if (appData != null) {
            Path jar = Paths.get(appData, ".minecraft", "versions", "1.21.11", "1.21.11.jar");
            if (Files.exists(jar)) {
                try (ZipFile zip = new ZipFile(jar.toFile())) {
                    ZipEntry entry = zip.getEntry("assets/minecraft/textures/item/totem_of_undying.png");
                    if (entry != null) {
                        try (InputStream stream = zip.getInputStream(entry)) {
                            BufferedImage image = ImageIO.read(stream);
                            if (image != null) {
                                System.out.println("  тотем: ванильная текстура " + image.getWidth() + "x" + image.getHeight());
                                return image;
                            }
                        }
                    }
                } catch (Exception exception) {
                    System.out.println("  тотем: не удалось прочитать jar (" + exception.getMessage() + ")");
                }
            }
        }
        System.out.println("  тотем: использую свою пиксельную иконку");
        return Textures.fallbackTotem();
    }

    private static String itemDefinition(String id) {
        return "{\n  \"model\": {\n    \"type\": \"minecraft:model\",\n"
                + "    \"model\": \"" + Model.NS + ":item/" + id + "\"\n"
                + "  }\n}\n";
    }

    private static String packMeta() {
        return "{\n  \"pack\": {\n    \"pack_format\": 75,\n"
                + "    \"supported_formats\": { \"min_inclusive\": 75, \"max_inclusive\": 75 },\n"
                + "    \"min_format\": [75, 0],\n    \"max_format\": [75, 0],\n"
                + "    \"description\": \"§dAnarchyArtifacts §7— сферы и талисманы\"\n"
                + "  }\n}\n";
    }

    private static void writeText(Path path, String content) throws Exception {
        Files.createDirectories(path.getParent());
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    private static void writePng(Path path, BufferedImage image) throws Exception {
        Files.createDirectories(path.getParent());
        ImageIO.write(image, "png", path.toFile());
    }

    private static void zipDirectory(Path source, Path destination) throws Exception {
        List<Path> files;
        try (Stream<Path> stream = Files.walk(source)) {
            files = stream.filter(Files::isRegularFile).sorted().toList();
        }
        try (OutputStream output = Files.newOutputStream(destination);
             ZipOutputStream zip = new ZipOutputStream(output)) {
            for (Path file : files) {
                String name = source.relativize(file).toString().replace('\\', '/');
                zip.putNextEntry(new ZipEntry(name));
                Files.copy(file, zip);
                zip.closeEntry();
            }
        }
    }

    private static void clearPreview() throws Exception {
        if (!Files.exists(PREVIEW)) {
            return;
        }
        try (Stream<Path> stream = Files.list(PREVIEW)) {
            for (Path entry : stream.toList()) {
                if (entry.getFileName().toString().equals("reference")) {
                    continue;
                }
                deleteRecursive(entry);
            }
        }
    }

    private static void deleteRecursive(Path path) throws Exception {
        if (!Files.exists(path)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(path)) {
            for (Path entry : stream.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(entry);
            }
        }
    }
}
