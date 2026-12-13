package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 按模板应用视图 VO（对齐前端 TemplateApplyConfig）。
 */
@Data
public class TemplateApplyVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String dimension;
    private Integer appliedTableCount;
    private Integer ruleCount;
    private String desc;
}
