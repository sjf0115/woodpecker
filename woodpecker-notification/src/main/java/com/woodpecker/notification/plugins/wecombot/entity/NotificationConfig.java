package com.woodpecker.notification.plugins.wecombot.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 企业微信机器人通知配置。
 */
@Data
@EqualsAndHashCode
@ToString
public class NotificationConfig {

    private String receiverType;
}
