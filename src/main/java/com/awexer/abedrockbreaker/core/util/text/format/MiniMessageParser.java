package com.awexer.abedrockbreaker.core.util.text.format;

import net.kyori.adventure.text.Component;

import java.lang.reflect.Method;

public class MiniMessageParser implements TextParser {
    private boolean available;
    private Object miniMessageInstance;
    private Method deserializeMethod;
    private Method escapeTagsMethod;

    public MiniMessageParser() {
        this.available = checkAvailability();
        if (available) {
            try {
                initializeMiniMessage();
            } catch (Exception ignore) {}
        }
    }

    private void initializeMiniMessage() {
        try {
            Class<?> miniMessageClass = Class.forName("net.kyori.adventure.text.minimessage.MiniMessage");

            Object instance;

            try {
                Method miniMessageMethod = miniMessageClass.getMethod("miniMessage");
                instance = miniMessageMethod.invoke(null);
            } catch (NoSuchMethodException e1) {
                try {
                    Method getMethod = miniMessageClass.getMethod("get");
                    instance = getMethod.invoke(null);
                } catch (NoSuchMethodException e2) {
                    instance = miniMessageClass.getDeclaredConstructor().newInstance();
                }
            }

            this.miniMessageInstance = instance;
            this.deserializeMethod = miniMessageClass.getMethod("deserialize", String.class);

            try {
                this.escapeTagsMethod = miniMessageClass.getMethod("escapeTags", String.class);
            } catch (NoSuchMethodException e) {
                this.escapeTagsMethod = miniMessageClass.getMethod("escapeTags", String.class);
            }

        } catch (Exception e) {
            this.available = false;
        }
    }

    @Override
    public Component parse(String text) {
        if (!this.available || this.miniMessageInstance == null || text == null || text.isEmpty()) {
            return Component.empty();
        }

        try {
            return (Component) deserializeMethod.invoke(miniMessageInstance, text);
        } catch (Exception e) {
            return Component.text(text);
        }
    }

    @Override
    public boolean supports(String text) {
        if (!this.available || this.miniMessageInstance == null ||
                this.escapeTagsMethod == null || text == null || text.isEmpty()) {
            return false;
        }

        try {
            String escaped = (String) escapeTagsMethod.invoke(miniMessageInstance, text);
            return !escaped.equals(text);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean checkAvailability() {
        try {
            Class.forName("net.kyori.adventure.text.minimessage.MiniMessage");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}