package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 质量规则 创建/编辑请求。
 */
@Data
public class QualityRuleRequest implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    /** strong / weak */
    private String level;
    /** 目标表名 */
    private String table;
    /** 所属模板名称 */
    private String template;
    private Long templateId;
    private String dimension;
    private String source;
    private List<String> tags;
    private Boolean enabled;
}
