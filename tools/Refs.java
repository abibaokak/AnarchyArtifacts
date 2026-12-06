import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Refs {

    public static void main(String[] args) throws Exception {
        String text = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8);
        Pattern pattern = Pattern.compile(
                "\\{\\\\\"kind\\\\\":\\\\\"(sphere|talisman)\\\\\",\\\\\"rarity\\\\\":\\\\\"([^\\\\]*)\\\\\","
                        + "\\\\\"role\\\\\":\\\\\"([^\\\\]*)\\\\\",\\\\\"name\\\\\":\\\\\"((?:[^\\\\]|\\\\.)*?)\\\\\","
                        + "\\\\\"price\\\\\":[0-9]+,\\\\\"stats\\\\\":\\\\\"[^\\\\]*\\\\\",\\\\\"icon\\\\\":\\\\\"([^\\\\]*)\\\\\","
                        + "\\\\\"iconType\\\\\":\\\\\"([^\\\\]*)\\\\\"");
        Matcher matcher = pattern.matcher(text);
        int index = 0;
        while (matcher.find()) {
            index++;
            System.out.printf("%2d  %-9s %-10s %-24s icon=%-26s type=%s%n",
                    index, matcher.group(1), matcher.group(2), decode(matcher.group(4)),
                    matcher.group(5), matcher.group(6));
        }
        System.out.println("total: " + index);
    }

    private static String decode(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 5 < value.length() && value.charAt(i + 1) == 'u') {
                sb.append((char) Integer.parseInt(value.substring(i + 2, i + 6), 16));
                i += 5;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
