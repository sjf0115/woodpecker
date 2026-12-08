package com.data.woodpecker.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通知发送器(渠道配置)，对应表 tb_notification_sender。
 * 按 workspace 隔离，对应 notification 模块的 SlaSenderMessage。
 */
@Data
public class NotificationSender implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    private Long workspaceId;

    /** 渠道类型: email/dingtalk/lark/wecombot */
    private String type;

    /** 发送器名称 */
    private String name;

    /** 渠道配置 JSON */
    private String config;

    private Long createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    private Long updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
