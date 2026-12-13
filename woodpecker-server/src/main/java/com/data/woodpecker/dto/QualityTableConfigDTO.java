package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 按表质量配置 DTO。
 */
@Data
public class QualityTableConfigDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String datasourceId;
    private String databaseName;
    private String tableName;
    private String description;
    private String path;
    private String owner;
    private Integer enabledRuleCount;
    private Integer totalRuleCount;
    private Date gmtCreate;
    private Date gmtModified;
}
