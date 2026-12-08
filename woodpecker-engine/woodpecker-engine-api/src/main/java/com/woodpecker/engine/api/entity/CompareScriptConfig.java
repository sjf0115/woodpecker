package com.woodpecker.engine.api.entity;

import lombok.Data;

import java.util.List;

/**
 * 数据对比配置（即脚本模式 JSON 结构，UI 模式与脚本模式共用同一提交模型）。
 * 字段命名保持与脚本 JSON 一致（下划线风格），保证前后端 JSON 双向兼容。
 *
 * 原位于 server 层 com.data.woodpecker.dto，作为引擎输入模型迁移至 engine-api。
 */
@Data
public class CompareScriptConfig {

    private CompareSide source;

    private CompareSide target;

    private CompareSetting setting;

    /**
     * 对比的一侧（A 表 / B 表 或 A SQL / B SQL）
     */
    @Data
    public static class CompareSide {
        /** 数据源类型: hive/mysql */
        private String type;
        /** 模式: table/sql */
        private String model;
        /** 数据源业务ID（data_source.datasource_id，执行时需要） */
        private String datasource_id;
        /** SQL 别名（SQL 模式建议填写） */
        private String alias;
        /** SQL 语句（SQL 模式必填） */
        private String sql;
        /** 库名（表模式必填） */
        private String database;
        /** 表名（表模式必填） */
        private String table;
        /** 分区表达式列表，如 ["dt=20261115"] 或 ["date=20201016/hour=10"] */
        private List<String> partition;
        /** 其他过滤条件，SQL 风格，无需 where */
        private String where;
        /** 唯一键（联合主键），source 与 target 按下标一一对应 */
        private List<String> primary_key;
        /** 等值匹配字段列表，source 与 target 按下标一一对应 */
        private List<String> column;
        /** 排除字段列表 */
        private List<String> exclude_column;
        /** 差值绝对值字段列表，source 与 target 按下标一一对应 */
        private List<String> threshold_column;
    }

    /**
     * 运行参数
     */
    @Data
    public static class CompareSetting {
        /** 结果输出模式 */
        private String output_model = "table";
        /** 结果输出表 */
        private String output_table = "";
        /** 差异率阈值，字段 diff_ratio <= threshold 视为通过 */
        private Double threshold = 0.1;
        /** 是否输出总体概况报告 */
        private Boolean overview_diff_report_output = true;
        /** 是否输出 Diff 明细（额外消耗计算资源，默认开启） */
        private Boolean detail_diff_report_output = true;
        /** 是否在执行完成/失败/超阈值时触发工作空间通知（Task12 由 CompareEngine 读取） */
        private Boolean notification_enabled = false;
    }
}
