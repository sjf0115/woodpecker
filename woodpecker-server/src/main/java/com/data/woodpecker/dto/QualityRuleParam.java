package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 质量规则 列表查询参数。
 */
@Data
public class QualityRuleParam implements Serializable {

    private static final long serialVersionUID = -1L;

    private String table;
    private String template;
    private String dimension;
    private String level;
    /** 名称模糊搜索 */
    private String keyword;
}
