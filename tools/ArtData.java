import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class ArtData {

    private ArtData() {
    }

    public static final class Palette {
        public final Color base;
        public final Color light;
        public final Color dark;
        public final Color accent;
        public final Color glow;
        public final Color metal;
        public final Color metalLight;
        public final Color metalDark;

        public Palette(int base, int light, int dark, int accent, int glow,
                       int metal, int metalLight, int metalDark) {
            this.base = new Color(base);
            this.light = new Color(light);
            this.dark = new Color(dark);
            this.accent = new Color(accent);
            this.glow = new Color(glow);
            this.metal = new Color(metal);
            this.metalLight = new Color(metalLight);
            this.metalDark = new Color(metalDark);
        }
    }

    public static final class ArtSpec {
        public final String id;
        public final String key;
        public final boolean sphere;
        public final String title;
        public final List<String> effects;
        public final String description;
        public final Palette palette;

        public ArtSpec(String id, String key, boolean sphere, String title,
                       List<String> effects, String description, Palette palette) {
            this.id = id;
            this.key = key;
            this.sphere = sphere;
            this.title = title;
            this.effects = List.copyOf(effects);
            this.description = description;
            this.palette = palette;
        }

        public String subtitle() {
            return sphere ? "Рельефная сфера · держите в руке" : "Тотем бессмертия · сияние чар";
        }
    }

    public static final Palette GUARDIAN = new Palette(
            0x3E7CB1, 0xBFE9FF, 0x123A5A, 0x7FE7FF, 0xE8FBFF,
            0x9FB8C8, 0xE4F4FF, 0x4A6478);
    public static final Palette EMPEROR = new Palette(
            0xC9A227, 0xFFF3C4, 0x5A3E0E, 0x8E44AD, 0xFFE9A8,
            0xD8B24A, 0xFFF0B8, 0x6B4A12);
    public static final Palette SEEKER = new Palette(
            0x0E7C74, 0xB9FFDA, 0x063B38, 0x5EEAD4, 0xC7FFF0,
            0x4E6E6A, 0xA8D8D2, 0x1B3A38);
    public static final Palette HUNTER = new Palette(
            0x3F6B2A, 0xD8E8B0, 0x1F3415, 0xF2B705, 0xFFE8A3,
            0x6B6250, 0xC8C0A0, 0x332E22);
    public static final Palette KEEPER = new Palette(
            0xB03A5B, 0xFFD6E0, 0x4A1626, 0xFF8FA3, 0xFFE3E9,
            0xD8A0AC, 0xFFE8EE, 0x6B3642);
    public static final Palette ANARCH = new Palette(
            0x7A0C16, 0xFF9AA2, 0x260307, 0xFF3B4E, 0xFF6B7A,
            0x3A2A2C, 0x8A6A6E, 0x120A0C);
    public static final Palette CURATOR = new Palette(
            0x3D2C8D, 0xE0D4FF, 0x171038, 0xA78BFA, 0xD8C8FF,
            0x8C86B8, 0xD8D4F0, 0x3A3458);
    public static final Palette WARDEN = new Palette(
            0x053B36, 0xB8FFF4, 0x021A18, 0x29D3B8, 0x7FFFF0,
            0x2E4A46, 0x8AB8B0, 0x0A1E1C);
    public static final Palette SHARD = new Palette(
            0x6D28D9, 0xDDD6FE, 0x2E1065, 0xA78BFA, 0xEDE9FE,
            0x9F7AEA, 0xE9D5FF, 0x4C1D95);

    public static List<ArtSpec> buildSpecs() {
        List<ArtSpec> specs = new ArrayList<>();

        specs.add(new ArtSpec("sphere_guardian", "guardian", true, "Сфера Стража",
                List.of("+2 брони", "+2 сердца", "−10% скорости"),
                "Древняя сфера, выкованная в недрах ледяной цитадели.", GUARDIAN));
        specs.add(new ArtSpec("sphere_emperor", "emperor", true, "Сфера Императора",
                List.of("+3 урона", "+1 скорость атаки", "−1 брони"),
                "Власть, отчеканенная в золоте и аметисте.", EMPEROR));
        specs.add(new ArtSpec("sphere_seeker", "seeker", true, "Сфера Искателя",
                List.of("+20% скорости", "Ночное зрение в Энде"),
                "Она всегда знает, где открывается следующий разлом.", SEEKER));
        specs.add(new ArtSpec("sphere_hunter", "hunter", true, "Сфера Охотника",
                List.of("+15% урона по мобам", "+10% дропа осколков"),
                "Трофей каждого, кто рискнул охотиться на тварей Края.", HUNTER));
        specs.add(new ArtSpec("sphere_keeper", "keeper", true, "Сфера Хранителя",
                List.of("+4 сердца", "Регенерация 1 HP / 4 с", "−2 урона"),
                "Тепло последнего очага не даёт ей погаснуть.", KEEPER));
        specs.add(new ArtSpec("sphere_anarch", "anarch", true, "Сфера Анарха",
                List.of("+5 урона", "+25% скорости", "−4 сердца"),
                "Осколок хаоса. Он не просит разрешения — он просто берёт.", ANARCH));
        specs.add(new ArtSpec("sphere_curator", "curator", true, "Сфера Куратора",
                List.of("+2 брони", "+10% сопр. отбрасыванию", "−5% урона"),
                "Она хранит порядок там, где даже время сбилось с пути.", CURATOR));
        specs.add(new ArtSpec("sphere_warden", "warden", true, "Сфера Вардена",
                List.of("+3 урона", "+2 брони", "−2 сердца"),
                "Эхо глубин, застывшее в форме тёмного кристалла.", WARDEN));

        specs.add(new ArtSpec("talisman_guardian", "guardian", false, "Талисман Стража",
                List.of("+2 брони", "+2 сердца", "−10% скорости"),
                "Оберег стража, который не покидал свой пост.", GUARDIAN));
        specs.add(new ArtSpec("talisman_emperor", "emperor", false, "Талисман Императора",
                List.of("+3 урона", "+10% скорости атаки", "−1 брони"),
                "Печать последнего императора, чьё имя стёрли из хроник.", EMPEROR));
        specs.add(new ArtSpec("talisman_seeker", "seeker", false, "Талисман Искателя",
                List.of("+20% скорости", "Ночное зрение в Энде"),
                "Компас, который указывает не на север, а на неизвестность.", SEEKER));
        specs.add(new ArtSpec("talisman_hunter", "hunter", false, "Талисман Охотника",
                List.of("+15% урона по мобам", "+10% дропа осколков"),
                "Клык, вырванный у твари, которая охотилась первой.", HUNTER));
        specs.add(new ArtSpec("talisman_keeper", "keeper", false, "Талисман Хранителя",
                List.of("+4 сердца", "Регенерация 1 HP / 4 с", "−2 урона"),
                "Сердце дома, которое бьётся даже в пустоте.", KEEPER));
        specs.add(new ArtSpec("talisman_anarch", "anarch", false, "Талисман Анарха",
                List.of("+5 урона", "+25% скорости", "−4 сердца"),
                "Последний довод тех, кто давно перестал слушать.", ANARCH));
        specs.add(new ArtSpec("talisman_curator", "curator", false, "Талисман Куратора",
                List.of("+2 брони", "+10% сопр. отбрасыванию", "−5% урона"),
                "Ключ от архива, в котором нет ни одной двери.", CURATOR));
        specs.add(new ArtSpec("talisman_warden", "warden", false, "Талисман Вардена",
                List.of("+3 урона", "+2 брони", "−2 сердца"),
                "Слепок с существа, которое слышит даже тишину.", WARDEN));

        return specs;
    }

    public static ArtSpec shardSpec() {
        return new ArtSpec("end_shard", "shard", false, "Осколок Энда",
                List.of("Материал для крафта", "и обмена"),
                "Кристаллизованная энергия межпространственных разломов.", SHARD);
    }
}
