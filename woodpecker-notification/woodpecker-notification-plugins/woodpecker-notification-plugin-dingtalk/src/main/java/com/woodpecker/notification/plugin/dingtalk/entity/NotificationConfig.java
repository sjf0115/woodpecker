package com.woodpecker.notification.plugin.dingtalk.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode
@ToString
public class NotificationConfig {

    private String receiverType;
}