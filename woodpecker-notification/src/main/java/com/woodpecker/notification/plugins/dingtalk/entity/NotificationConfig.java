package com.woodpecker.notification.plugins.dingtalk.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 钉钉通知配置。
 */
@Data
@EqualsAndHashCode
@ToString
public class NotificationConfig {

    private String receiverType;
}
