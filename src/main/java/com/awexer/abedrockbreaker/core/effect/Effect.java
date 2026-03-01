package com.awexer.abedrockbreaker.core.effect;

import lombok.Data;

import java.util.Map;

@Data
public class Effect {
    private final String id;
    private final String type;
    private final String locationType;
    private final Map<String, Object> effectData;
}
