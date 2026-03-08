package com.woodpecker.common.config;

import java.util.Map;

/**
 * SinkConfig
 */
public class SinkConfig extends BaseConfig {

    public SinkConfig() {}

    public SinkConfig(String plugin, Map<String,Object> config) {
        super(plugin, config);
    }

    public SinkConfig(String plugin, String type, Map<String,Object> config) {
        super(plugin, type, config);
    }
}
