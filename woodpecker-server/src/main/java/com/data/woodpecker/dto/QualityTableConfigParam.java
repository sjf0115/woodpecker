package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 按表质量配置 列表查询参数。
 */
@Data
public class QualityTableConfigParam implements Serializable {

    private static final long serialVersionUID = -1L;

    private String tableName;
    private String datasourceId;
    private String databaseName;
    private String keyword;
}
