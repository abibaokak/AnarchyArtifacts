package ru.anarchy.artifacts.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;

/**
 * Небольшая обёртка над MiniMessage.
 * Все предметные компоненты принудительно получают italic=false,
 * иначе Minecraft рисует лор курсивом.
 */
public final class Text {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private Text() {
    }

    public static Component mm(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        return MM.deserialize(input).decoration(TextDecoration.ITALIC, false);
    }

    public static Component item(Component component) {
        if (component == null) {
            return Component.empty();
        }
        return Component.empty()
                .decoration(TextDecoration.ITALIC, false)
                .append(component.decoration(TextDecoration.ITALIC, false));
    }
}
