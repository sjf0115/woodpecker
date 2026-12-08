package com.data.woodpecker.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统/工作空间配置，对应表 tb_config。
 * workspaceId=-1 表示全局配置。
 */
@Data
public class Config implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    private Long workspaceId;

    private String varKey;

    private String varValue;

    private Boolean isDefault;

    private Long createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    private Long updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
