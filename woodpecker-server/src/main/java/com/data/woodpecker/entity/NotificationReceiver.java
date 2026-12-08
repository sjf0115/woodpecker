package com.data.woodpecker.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通知接收器(收件人配置)，对应表 tb_notification_receiver。
 * 精简 SLA 外壳，绑定到某个发送器(senderId)，按 workspace 隔离，对应 notification 模块的 SlaConfigMessage。
 */
@Data
public class NotificationReceiver implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    private Long workspaceId;

    /** 关联发送器ID(tb_notification_sender.id) */
    private Long senderId;

    /** 渠道类型(冗余自发送器): email/dingtalk/lark/wecombot */
    private String type;

    /** 收件人配置 JSON */
    private String config;

    private Long createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    private Long updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
