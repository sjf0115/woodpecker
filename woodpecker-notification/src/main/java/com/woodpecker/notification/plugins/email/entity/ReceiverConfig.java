package com.woodpecker.notification.plugins.email.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 邮件收件人配置(to/cc)。
 */
@Data
@EqualsAndHashCode
@ToString
public class ReceiverConfig {

    private String to;

    private String cc;
}
