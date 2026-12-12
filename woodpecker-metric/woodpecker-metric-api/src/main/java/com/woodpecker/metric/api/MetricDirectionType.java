package com.woodpecker.metric.api;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

public enum MetricDirectionType {
    /**
     * 0-positive
     * 1-negative
     */
    POSITIVE(0,"positive"),
    NEGATIVE(1,"negative");

    MetricDirectionType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    @Getter
    private final int code;
    private final String description;

    @JsonValue
    public String getDescription() {
        return description;
    }

    private static final Map<Integer, MetricDirectionType> VALUES_MAP = new HashMap<>();

    static {
        for (MetricDirectionType type : MetricDirectionType.values()) {
            VALUES_MAP.put(type.code,type);
        }
    }

    public static MetricDirectionType of(Integer code) {
        if (VALUES_MAP.containsKey(code)) {
            return VALUES_MAP.get(code);
        }
        throw new IllegalArgumentException("invalid code : " + code);
    }

}