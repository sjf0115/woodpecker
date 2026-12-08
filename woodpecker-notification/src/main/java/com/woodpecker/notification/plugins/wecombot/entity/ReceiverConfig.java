package com.woodpecker.notification.plugins.wecombot.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 企业微信机器人收件人配置。
 */
@Data
@EqualsAndHashCode
@ToString
public class ReceiverConfig {

    private String webhook;
}
