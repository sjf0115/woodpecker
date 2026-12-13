package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 按表质量配置 创建/编辑请求。
 */
@Data
public class QualityTableConfigRequest implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String datasourceId;
    private String databaseName;
    private String tableName;
    private String description;
    private String path;
    private String owner;
}
