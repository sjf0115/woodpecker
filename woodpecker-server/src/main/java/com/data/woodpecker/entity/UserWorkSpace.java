package com.data.woodpecker.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户-工作空间关联，对应表 tb_user_workspace。
 * roleId=1 表示工作空间管理员（硬编码约定，无独立角色表）。
 */
@Data
public class UserWorkSpace implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    private Long userId;

    private Long workspaceId;

    /** 角色:1-管理员 */
    private Long roleId;

    private Long createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    private Long updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
