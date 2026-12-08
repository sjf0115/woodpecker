package com.data.woodpecker.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工作空间（多租户核心，资源隔离边界）。
 * 表名 tb_workspace，去除 MyBatis-Plus 注解（改用注解式 Mapper）。
 * 依赖 mybatis map-underscore-to-camel-case 自动映射 create_by->createBy 等。
 */
@Data
public class WorkSpace implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    private String name;

    private Long createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    private Long updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
}
