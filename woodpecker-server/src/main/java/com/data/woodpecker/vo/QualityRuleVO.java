package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 质量规则 VO（对齐前端 QualityRule）。
 */
@Data
public class QualityRuleVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String level;
    private String table;
    private String template;
    private String dimension;
    private String source;
    private List<String> tags;
}
