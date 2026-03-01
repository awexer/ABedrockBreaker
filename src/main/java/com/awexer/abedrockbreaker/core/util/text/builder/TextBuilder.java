package com.awexer.abedrockbreaker.core.util.text.builder;

import com.awexer.abedrockbreaker.core.util.text.ColorParser;
import com.awexer.abedrockbreaker.core.util.text.ParseFactory;
import com.awexer.abedrockbreaker.core.util.text.placeholders.Placeholder;
import com.awexer.abedrockbreaker.core.util.text.placeholders.Placeholders;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TextBuilder {
    private String text = "";
    private Parse parseType = Parse.AUTO;
    private boolean parsePAPI;
    private Player player;
    private final List<Placeholder<?>> placeholders = new ArrayList<>();

    public static TextBuilder builder() {
        return new TextBuilder();
    }

    public TextBuilder text(String text) {
        this.text = text;
        return this;
    }

    public TextBuilder parseType(Parse parseType) {
        this.parseType = parseType;
        return this;
    }

    public TextBuilder placeholder(Placeholder<?> placeholder) {
        this.placeholders.add(placeholder);
        return this;
    }

    public TextBuilder placeholders(Placeholder<?>... placeholders) {
        this.placeholders.addAll(Arrays.asList(placeholders));
        return this;
    }

    public TextBuilder player(Player plr) {
        this.player = plr;
        return this;
    }

    public TextBuilder parsePapi(boolean b) {
        this.parsePAPI = b;
        return this;
    }

    public Component build() {
        if (text == null) return
                Component.empty();

        String result = text;

        if (!placeholders.isEmpty())
            for (Placeholder<?> placeholder : placeholders)
                result = placeholder.parse(result);

        if (parsePAPI)
            result = player != null
                    ? Placeholders.resolve(player, result)
                    : Placeholders.resolve(result);

        Component resultComponent = Component.text(result);

        if (parseType != null && !parseType.equals(Parse.NONE)) {
            switch (parseType) {
                case LEGACY:
                    resultComponent = ParseFactory.legacyParser().parse(result);
                    break;
                case MINI_MESSAGE:
                    resultComponent = ParseFactory.miniMessageParser().parse(result);
                    break;
                case AUTO:
                    resultComponent = ColorParser.parse(result);
                    break;
            }
        }

        return resultComponent;
    }
}
