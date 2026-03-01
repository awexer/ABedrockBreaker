package com.awexer.abedrockbreaker.core.util.text.format;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LegacyParser implements TextParser {
    private final HexParser hexParser = new HexParser();

    private static final Pattern LEGACY_COLOR_PATTERN =
            Pattern.compile("&([#0-9a-fk-orA-FK-OR])");

    private static final Pattern LEGACY_PATTERN =
            Pattern.compile("[&§][#0-9a-fk-orA-FK-OR]");

    @Override
    public Component parse(String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }

        String processed = replaceLegacyColors(text);
        processed = hexParser.processHexColors(processed);

        return LegacyComponentSerializer.legacySection().deserialize(processed);
    }

    @Override
    public boolean supports(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        return LEGACY_PATTERN.matcher(text).find() ||
                hexParser.containsHexColors(text);
    }

    private String replaceLegacyColors(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        Matcher matcher = LEGACY_COLOR_PATTERN.matcher(text);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            matcher.appendReplacement(result, "§" + matcher.group(1));
        }
        matcher.appendTail(result);

        return result.toString();
    }
}