package com.data.woodpecker.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据对比字段级结果
 */
@Data
public class DataCompareFieldResult {
    private Long id;
    private Long executionId;
    /** A侧字段名 */
    private String sourceField;
    /** B侧字段名 */
    private String targetField;
    /** EQUAL-等值匹配 / ABS-差值绝对值 */
    private String diffType;
    private Long matchedRows;
    private Long mismatchedRows;
    /** 差异率 */
    private Double diffRatio;
    /** 是否通过阈值 */
    private Boolean pass;
    private LocalDateTime createdAt;
}
