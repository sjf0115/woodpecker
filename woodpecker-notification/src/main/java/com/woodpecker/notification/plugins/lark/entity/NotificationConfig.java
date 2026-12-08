package com.woodpecker.notification.plugins.lark.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 飞书通知配置。
 */
@Data
@EqualsAndHashCode
@ToString
public class NotificationConfig {

    private String receiverType;
}
