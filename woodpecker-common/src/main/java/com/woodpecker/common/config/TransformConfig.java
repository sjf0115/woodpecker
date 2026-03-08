package com.woodpecker.common.config;

import java.util.Map;

/**
 * TransformConfig
 */
public class TransformConfig extends BaseConfig {

    public TransformConfig() {}

    public TransformConfig(String plugin, Map<String,Object> config) {
        super(plugin, config);
    }

    public TransformConfig(String plugin, String type, Map<String,Object> config) {
        super(plugin, type, config);
    }
}
