package com.woodpecker.engine.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单对字段的对比结果（引擎已完成指标解析与差异率计算）。
 * server 层只做阈值判定与落库，无需理解引擎内部的 SQL 列命名约定。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldCompareResult {

    /** Diff 类型：等值匹配 */
    public static final String DIFF_TYPE_EQUAL = "EQUAL";
    /** Diff 类型：差值绝对值 */
    public static final String DIFF_TYPE_ABS = "ABS";

    /** A 侧字段名 */
    private String sourceField;

    /** B 侧字段名 */
    private String targetField;

    /** Diff 逻辑类型：EQUAL / ABS */
    private String diffType;

    /** 匹配行数（仅 EQUAL 类型有值） */
    private Long matchedRows;

    /** 不匹配行数（仅 EQUAL 类型有值） */
    private Long mismatchedRows;

    /** 差异率 */
    private double diffRatio;
}
