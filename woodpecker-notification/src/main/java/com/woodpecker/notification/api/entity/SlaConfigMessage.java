package com.woodpecker.notification.api.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;

/**
 * 接收人配置(如收件邮箱、webhook 等)。
 */
@Data
@EqualsAndHashCode
@ToString
public class SlaConfigMessage implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    /**
     * receiver type
     */
    private String type;

    /**
     * receiver config like config email address and receiver type
     */
    private String config;

}
