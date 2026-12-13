package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 按表质量配置 VO（对齐前端 TableConfig）。
 */
@Data
public class QualityTableConfigVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String tableName;
    private String description;
    private String path;
    private Integer enabledRuleCount;
    private Integer totalRuleCount;
    private String owner;
}
