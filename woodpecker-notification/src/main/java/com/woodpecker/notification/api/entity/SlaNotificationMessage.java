package com.woodpecker.notification.api.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;

/**
 * 通知消息体(主题 + 正文)。
 */
@Data
@EqualsAndHashCode
@ToString
public class SlaNotificationMessage implements Serializable {

    private Long slaId;

    private String subject;

    private String message;
}
