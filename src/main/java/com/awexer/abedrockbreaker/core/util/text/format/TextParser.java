package com.awexer.abedrockbreaker.core.util.text.format;

import net.kyori.adventure.text.Component;

public interface TextParser {
    Component parse(String text);

    boolean supports(String text);
}
