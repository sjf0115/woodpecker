package com.woodpecker.notification.api.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 单个渠道的发送结果记录。
 */
@Data
@ToString
@EqualsAndHashCode
public class SlaNotificationResultRecord {

    private static final long serialVersionUID = -1L;

    private Boolean status;

    private String message;

    public SlaNotificationResultRecord() {
        this.status = false;
    }
}
