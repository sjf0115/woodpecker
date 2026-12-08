package com.data.woodpecker.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 数据源（config-JSON 模型，移植自 profile-platform）。
 * datasourceId 为业务ID，config 为连接器所需的 JSON 参数串。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataSource {
    private Long id;
    // 所属工作空间ID（租户隔离）
    private Long workspaceId;
    // 数据源状态 1-启用,2-停用
    private Integer status;
    // 数据源业务ID
    private String datasourceId;
    // 数据源名称
    private String datasourceName;
    // 数据源描述信息
    private String datasourceDesc;
    // 数据源类型
    private String datasourceType;
    // 数据源配置信息(JSON)
    private String config;
    // 数据源创建方式：1-系统内置,2-自定义
    private Integer sourceType;
    // 数据源负责人
    private String owner;
    private String ownerName;
    // 数据源创建人
    private String creator;
    // 数据源修改人
    private String modifier;
    // 创建时间
    private Date gmtCreate;
    // 修改时间
    private Date gmtModified;
}
