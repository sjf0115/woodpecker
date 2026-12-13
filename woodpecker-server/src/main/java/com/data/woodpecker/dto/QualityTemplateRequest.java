package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 质量规则模板 创建/编辑请求。
 */
@Data
public class QualityTemplateRequest implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String dimension;
    private String scope;
    private String desc;
    /** system / custom */
    private String category;
}
