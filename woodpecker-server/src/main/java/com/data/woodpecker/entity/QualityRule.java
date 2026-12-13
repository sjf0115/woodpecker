package com.data.woodpecker.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 质量规则（DO，对应表 quality_rule）。
 * 属性名对齐前端类型键：table/template/desc；tags 在 DO 侧为 JSON 字符串。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityRule implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private Long workspaceId;
    /** 规则名称 */
    private String name;
    /** 重要程度: strong-强规则 / weak-弱规则 */
    private String level;
    /** 目标表名（列 table_name） */
    private String table;
    /** 所属模板名称（列 template_name） */
    private String template;
    /** 所属模板ID */
    private Long templateId;
    /** 质量维度 */
    private String dimension;
    /** 配置来源: 按表配置 / 按模板配置 */
    private String source;
    /** 标签 JSON 数组字符串 */
    private String tags;
    /** 是否启用 */
    private Boolean enabled;
    private String creator;
    private String modifier;
    private Date gmtCreate;
    private Date gmtModified;
}
