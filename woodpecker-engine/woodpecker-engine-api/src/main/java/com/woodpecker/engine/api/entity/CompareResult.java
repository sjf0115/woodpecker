package com.woodpecker.engine.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 对比执行结构化结果：概况指标 + 字段级结果 + Diff 明细 + 实际执行的 SQL。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompareResult {

    // ==================== 概况 ====================

    /** A 侧行数 */
    private long sourceRows;

    /** B 侧行数 */
    private long targetRows;

    /** 唯一键匹配行数 */
    private long matchedRows;

    /** 仅 A 侧存在的行数 */
    private long onlyInSource;

    /** 仅 B 侧存在的行数 */
    private long onlyInTarget;

    /** 匹配率（sourceRows 为 0 时为 null） */
    private Double matchRate;

    // ==================== 字段级结果 ====================

    /** 每对字段的 diff 指标（引擎已计算完成） */
    @Builder.Default
    private List<FieldCompareResult> fieldResults = new ArrayList<>();

    // ==================== 明细与 SQL ====================

    /** Diff 明细行（未开启明细输出时为空列表） */
    @Builder.Default
    private List<Map<String, Object>> detailRows = new ArrayList<>();

    /** 实际执行的 SQL（按执行顺序） */
    @Builder.Default
    private List<String> executedSqls = new ArrayList<>();

    /**
     * 概况指标 → Map（供 server 层序列化为 summary_json，保持既有 key 不变）
     */
    public Map<String, Object> toSummaryMap() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("source_rows", sourceRows);
        summary.put("target_rows", targetRows);
        summary.put("matched_rows", matchedRows);
        summary.put("only_in_source", onlyInSource);
        summary.put("only_in_target", onlyInTarget);
        summary.put("match_rate", matchRate);
        return summary;
    }
}
