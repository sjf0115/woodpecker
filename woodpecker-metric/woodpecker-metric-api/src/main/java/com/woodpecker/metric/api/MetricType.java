package com.woodpecker.metric.api;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum MetricType {
    /**
     * 0-single_table
     * 1-single_table_custom_sql
     * 2-multi_table_accuracy
     * 3-multi_table_comparison
     */
    SINGLE_TABLE(0,"single_table"),
    SINGLE_TABLE_CUSTOM_SQL(1,"single_table_custom_sql"),
    MULTI_TABLE_ACCURACY(2,"multi_table_accuracy"),
    MULTI_TABLE_VALUE_COMPARISON(3,"multi_table_value_comparison");

    MetricType(int code, String description) {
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

    private static final Map<Integer, MetricType> VALUES_MAP = new HashMap<>();

    static {
        for (MetricType type : MetricType.values()) {
            VALUES_MAP.put(type.code,type);
        }
    }

    public static MetricType of(Integer status) {
        if (VALUES_MAP.containsKey(status)) {
            return VALUES_MAP.get(status);
        }
        throw new IllegalArgumentException("invalid code : " + status);
    }

    public boolean isSingleTable () {
        return code == 0 || code == 1;
    }
}