package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 质量规则模板 列表查询参数。
 */
@Data
public class QualityTemplateParam implements Serializable {

    private static final long serialVersionUID = -1L;

    private String dimension;
    private String category;
    private String keyword;
}
