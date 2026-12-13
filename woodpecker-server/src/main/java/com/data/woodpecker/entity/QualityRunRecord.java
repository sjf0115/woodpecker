package com.data.woodpecker.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 质量运行记录（DO，对应表 quality_run_record）。
 * 本期只读查询 + 大盘聚合；由后续执行器写入。tags 为 JSON 字符串。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityRunRecord implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private Long workspaceId;
    /** 监控任务ID */
    private Long monitorId;
    /** 规则ID */
    private Long ruleId;
    /** 规则名称 */
    private String ruleName;
    /** 质量维度 */
    private String dimension;
    /** 标签 JSON 数组字符串 */
    private String tags;
    /** 校验状态: checking/pass/strong-red/strong-orange/weak-red/weak-orange/fail */
    private String checkStatus;
    /** 问题处置 */
    private String problemHandle;
    /** 处理状态: 待处理/处理中/已完成/已关闭 */
    private String handleStatus;
    /** 重要程度: strong/weak */
    private String level;
    private Date gmtCreate;
}
