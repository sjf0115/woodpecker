package com.woodpecker.metric.api;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum MetricActualValueType {
    /**
     * 0-database
     * 1-table
     * 2-column
     */
    COUNT(0, "count"),
    PERCENTAGE(0,"percentage"),
    LIST(1,"list");

    MetricActualValueType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    private final int code;
    private final String description;

    public int getCode() {
        return code;
    }

    @JsonValue
    public String getDescription() {
        return description;
    }

    private static final Map<Integer, MetricActualValueType> VALUES_MAP = new HashMap<>();

    static {
        for (MetricActualValueType type : MetricActualValueType.values()) {
            VALUES_MAP.put(type.code,type);
        }
    }

    public static MetricActualValueType of(Integer status) {
        if (VALUES_MAP.containsKey(status)) {
            return VALUES_MAP.get(status);
        }
        throw new IllegalArgumentException("invalid code : " + status);
    }
}