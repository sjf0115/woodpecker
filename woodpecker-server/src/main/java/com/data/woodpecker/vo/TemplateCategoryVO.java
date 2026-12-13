package com.data.woodpecker.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 模板库左侧维度分类 VO（对齐前端 TemplateCategory）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemplateCategoryVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private String name;
    private Integer count;
}
