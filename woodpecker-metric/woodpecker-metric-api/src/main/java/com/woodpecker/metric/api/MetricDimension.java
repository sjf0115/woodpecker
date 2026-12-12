package com.woodpecker.metric.api;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum MetricDimension {
    /**
     * 0-completeness
     * 1-consistency
     * 2-effectiveness
     * 3-timeliness
     * 4-uniqueness
     * 5-accuracy
     */
    COMPLETENESS(0,"completeness"),
    CONSISTENCY(1,"consistency"),
    EFFECTIVENESS(2,"effectiveness"),
    TIMELINESS(3,"timeliness"),
    UNIQUENESS(2,"uniqueness"),
    ACCURACY(3,"accuracy");

    MetricDimension(int code, String description) {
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

    private static final Map<Integer, MetricDimension> VALUES_MAP = new HashMap<>();

    static {
        for (MetricDimension type : MetricDimension.values()) {
            VALUES_MAP.put(type.code,type);
        }
    }

    public static MetricDimension of(Integer status) {
        if (VALUES_MAP.containsKey(status)) {
            return VALUES_MAP.get(status);
        }
        throw new IllegalArgumentException("invalid code : " + status);
    }
}