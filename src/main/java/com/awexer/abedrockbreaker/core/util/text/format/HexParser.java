package com.awexer.abedrockbreaker.core.util.text.format;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HexParser {
    private static final Pattern HEX_PATTERN =
            Pattern.compile("#([a-fA-F0-9]{6}|[a-fA-F0-9]{3})");

    public String processHexColors(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        Matcher matcher = HEX_PATTERN.matcher(text);
        StringBuilder processed = new StringBuilder();

        int lastEnd = 0;
        while (matcher.find()) {
            processed.append(text, lastEnd, matcher.start());

            String hex = matcher.group(1);
            if (hex.length() == 3) {
                hex = expandShortHex(hex);
            }

            processed.append(convertHexToLegacy(hex));

            lastEnd = matcher.end();
        }

        processed.append(text.substring(lastEnd));

        return processed.toString();
    }

    public boolean containsHexColors(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return HEX_PATTERN.matcher(text).find();
    }

    private String expandShortHex(String shortHex) {
        if (shortHex.length() != 3) {
            return shortHex;
        }

        char[] chars = shortHex.toCharArray();
        StringBuilder expanded = new StringBuilder();

        for (char c : chars) {
            expanded.append(c).append(c);
        }

        return expanded.toString();
    }

    private String convertHexToLegacy(String hex) {
        if (hex.length() != 6) {
            return "#" + hex;
        }

        StringBuilder legacy = new StringBuilder("§x");
        for (char c : hex.toCharArray()) {
            legacy.append("§").append(c);
        }

        return legacy.toString();
    }
}