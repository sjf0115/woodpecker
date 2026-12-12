package com.woodpecker.metric.api;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum MetricLevel {
    /**
     * 0-database
     * 1-table
     * 2-column
     */
    NONE(0, "none"),
    DATABASE(1,"database"),
    TABLE(2,"table"),
    COLUMN(3,"column");

    MetricLevel(int code, String description) {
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

    private static final Map<Integer, MetricLevel> VALUES_MAP = new HashMap<>();

    static {
        for (MetricLevel type : MetricLevel.values()) {
            VALUES_MAP.put(type.code,type);
        }
    }

    public static MetricLevel of(Integer status) {
        if (VALUES_MAP.containsKey(status)) {
            return VALUES_MAP.get(status);
        }
        throw new IllegalArgumentException("invalid code : " + status);
    }
}