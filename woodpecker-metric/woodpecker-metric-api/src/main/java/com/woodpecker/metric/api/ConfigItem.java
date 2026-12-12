package com.woodpecker.metric.api;

public class ConfigItem {

    private final String esLabel;

    private final String zhLabel;

    private final String key;

    private final boolean supportMultiple;

    public ConfigItem(String esLabel, String zhLabel, String key) {
        this.esLabel = esLabel;
        this.zhLabel = zhLabel;
        this.key = key;
        this.supportMultiple = false;
    }

    public ConfigItem(String esLabel, String zhLabel, String key, boolean supportMultiple) {
        this.esLabel = esLabel;
        this.zhLabel = zhLabel;
        this.key = key;
        this.supportMultiple = supportMultiple;
    }

    public String getKey() {
        return key;
    }

    public String getLabel(boolean isEn) {
        return isEn ? esLabel : zhLabel;
    }

    public boolean isSupportMultiple() {
        return supportMultiple;
    }
}
