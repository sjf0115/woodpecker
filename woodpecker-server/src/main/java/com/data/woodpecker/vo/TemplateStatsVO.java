package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 模板库顶部统计 VO（对齐前端 getTemplateStats 返回结构）。
 */
@Data
public class TemplateStatsVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private String dimensionType;
    private Integer relatedTemplateCount;
    private Integer relatedRuleCount;
    private Integer systemCount;
    private Integer customCount;
}
