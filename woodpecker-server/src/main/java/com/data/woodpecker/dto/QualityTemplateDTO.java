package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 质量规则模板 DTO。
 */
@Data
public class QualityTemplateDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String dimension;
    private String scope;
    private Integer ruleCount;
    private String desc;
    private String category;
    private Integer status;
    private String creator;
    private Date gmtCreate;
    private Date gmtModified;
}
