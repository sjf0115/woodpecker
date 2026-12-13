package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 质量规则模板 VO（对齐前端 RuleTemplate）。
 */
@Data
public class QualityTemplateVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String dimension;
    private String scope;
    private Integer ruleCount;
    private String desc;
    private String category;
}
