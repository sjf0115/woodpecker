package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 质量规则 DTO（tags 为字符串数组，供前端直接使用）。
 */
@Data
public class QualityRuleDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String level;
    private String table;
    private String template;
    private Long templateId;
    private String dimension;
    private String source;
    private List<String> tags;
    private Boolean enabled;
    private String creator;
    private Date gmtCreate;
    private Date gmtModified;
}
