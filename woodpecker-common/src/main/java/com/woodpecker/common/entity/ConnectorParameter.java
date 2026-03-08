package com.woodpecker.common.entity;

import lombok.Data;

import java.util.Map;

@Data
public class ConnectorParameter {

    private String type;

    private Map<String,Object> parameters;
}
