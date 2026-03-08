package com.woodpecker.common.entity.job;

import lombok.Data;

import java.util.Map;

@Data
public class NotificationParameter {

    private String type;

    private Map<String,Object> config;

    private Map<String,Object> receiver;
}
