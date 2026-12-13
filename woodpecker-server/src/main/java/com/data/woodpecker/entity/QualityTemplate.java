package com.data.woodpecker.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 质量规则模板（DO，对应表 quality_template）。
 * 移植画像平台分层风格：name/dimension/scope/desc/category。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityTemplate implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private Long workspaceId;
    /** 模板名称 */
    private String name;
    /** 质量维度: 完整性/准确性/一致性/时效性/唯一性/有效性 */
    private String dimension;
    /** 作用范围: 表级/字段级/自定义 */
    private String scope;
    /** 关联规则数量 */
    private Integer ruleCount;
    /** 模板描述（列 description） */
    private String desc;
    /** 分类: system-系统 / custom-自定义 */
    private String category;
    /** 状态: 1-启用, 2-停用 */
    private Integer status;
    private String creator;
    private String modifier;
    private Date gmtCreate;
    private Date gmtModified;
}
