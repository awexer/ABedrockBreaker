package com.awexer.abedrockbreaker.core.util.text;

import com.awexer.abedrockbreaker.core.util.text.format.LegacyParser;
import com.awexer.abedrockbreaker.core.util.text.format.TextParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ColorParser {
    private static final List<TextParser> PARSERS = Arrays.asList(
            ParseFactory.miniMessageParser(),
            ParseFactory.legacyParser()
    );

    public static Component parse(String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty().decoration(TextDecoration.ITALIC, false);
        }

        for (TextParser parser : PARSERS) {
            if (parser.supports(text)) {
                try {
                    return parser.parse(text).decoration(TextDecoration.ITALIC, false);
                } catch (Exception ignore) {}
            }
        }

        return new LegacyParser().parse(text).decoration(TextDecoration.ITALIC, false);
    }

    public static List<Component> parseList(List<String> texts) {
        return texts.stream()
                .map(ColorParser::parse)
                .collect(Collectors.toList());
    }
}
