package com.awexer.abedrockbreaker.core.util.text;

import com.awexer.abedrockbreaker.core.util.text.format.LegacyParser;
import com.awexer.abedrockbreaker.core.util.text.format.MiniMessageParser;

public class ParseFactory {
    public static LegacyParser legacyParser() {
        return new LegacyParser();
    }

    public static MiniMessageParser miniMessageParser() {
        return new MiniMessageParser();
    }
}
