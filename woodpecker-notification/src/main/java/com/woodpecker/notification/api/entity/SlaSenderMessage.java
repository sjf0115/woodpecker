package com.woodpecker.notification.api.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;

/**
 * 发送渠道(如某个 email/dingtalk 配置)，按 workspace 隔离。
 */
@Data
@EqualsAndHashCode
@ToString
public class SlaSenderMessage implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    private Long workspaceId;

    private String type;

    private String name;

    private String config;
}
