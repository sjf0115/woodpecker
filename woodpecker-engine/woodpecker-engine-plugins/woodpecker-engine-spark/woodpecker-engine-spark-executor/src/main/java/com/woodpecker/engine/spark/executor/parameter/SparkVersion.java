package com.woodpecker.engine.spark.executor.parameter;

public enum SparkVersion {

    /**
     * 0 SPARK1
     * 1 SPARK2
     */
    SPARK2(0, "SPARK2"),
    SPARK3(1, "SPARK3");

    SparkVersion(int code, String description) {
        this.code = code;
        this.description = description;
    }

    private final int code;
    private final String description;

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
