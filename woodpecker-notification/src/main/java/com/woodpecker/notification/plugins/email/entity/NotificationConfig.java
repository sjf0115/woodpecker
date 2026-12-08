package com.woodpecker.notification.plugins.email.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 邮件通知配置。
 */
@Data
@EqualsAndHashCode
@ToString
public class NotificationConfig {

    private String receiverType;
}
