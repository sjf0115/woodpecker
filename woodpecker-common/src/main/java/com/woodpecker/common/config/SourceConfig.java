package com.woodpecker.common.config;

import java.util.Map;

/**
 * SourceConfig
 */
public class SourceConfig extends BaseConfig {

    public SourceConfig() {}

    public SourceConfig(String plugin, Map<String,Object> config) {
        super(plugin, config);
    }

    public SourceConfig(String plugin, String type, Map<String,Object> config) {
        super(plugin, type, config);
    }
}
