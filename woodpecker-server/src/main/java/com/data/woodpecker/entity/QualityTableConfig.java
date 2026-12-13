package com.data.woodpecker.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 按表质量配置（DO，对应表 quality_table_config）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityTableConfig implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private Long workspaceId;
    /** 数据源业务ID */
    private String datasourceId;
    /** 库名 */
    private String databaseName;
    /** 表名 */
    private String tableName;
    /** 表描述 */
    private String description;
    /** 所属路径(project/库) */
    private String path;
    /** 负责人 */
    private String owner;
    /** 启用规则数 */
    private Integer enabledRuleCount;
    /** 规则总数 */
    private Integer totalRuleCount;
    private Date gmtCreate;
    private Date gmtModified;
}
