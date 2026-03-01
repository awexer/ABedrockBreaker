package com.awexer.abedrockbreaker.core.util.text.placeholders;

public class Placeholder<T> {
    private final String placeholder;
    private final T value;

    public Placeholder(String placeholder, T value) {
        this.placeholder = placeholder;
        this.value = value;
    }

    public String parse(String text) {
        try {
            return text.replace(placeholder, value.toString());
        } catch (Exception e) {
            return text;
        }
    }
}
