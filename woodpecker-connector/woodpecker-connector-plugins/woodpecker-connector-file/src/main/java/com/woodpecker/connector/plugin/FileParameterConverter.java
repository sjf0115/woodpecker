package com.woodpecker.connector.plugin;

import com.woodpecker.connector.api.ParameterConverter;

import java.util.Map;

public class FileParameterConverter implements ParameterConverter {

    @Override
    public Map<String, Object> converter(Map<String, Object> parameter) {
        return parameter;
    }
}
