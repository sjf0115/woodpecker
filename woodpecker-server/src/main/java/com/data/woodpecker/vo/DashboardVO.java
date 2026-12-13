package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 质量大盘聚合 VO（对齐前端 DashboardData）。
 * 由 QualityRunRecordService 基于 quality_run_record / quality_table_config 聚合构建。
 */
@Data
public class DashboardVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Double dimensionPassRate;
    private List<DimensionPassRate> dimensions;
    private Focus focus;
    private List<TrendPoint> trend;
    private Integer statusTotal;
    private List<StatusSlice> statusDistribution;
    private List<TopProblemTable> topProblemTables;
    private List<TopProblemOwner> topProblemOwners;

    @Data
    public static class DimensionPassRate implements Serializable {
        private String dimension;
        private Integer passed;
        private Integer total;
    }

    @Data
    public static class Focus implements Serializable {
        private Integer configuredTableCount;
        private Integer problemTableCount;
        private Integer strongProblemTableCount;
        private Integer weakProblemTableCount;
    }

    @Data
    public static class TrendPoint implements Serializable {
        private String label;
        private Integer value;
    }

    @Data
    public static class StatusSlice implements Serializable {
        private String key;
        private String label;
        private Integer value;
        private String color;
    }

    @Data
    public static class TopProblemTable implements Serializable {
        private String table;
        private String project;
        private Integer problemRuleCount;
        private Integer strongRed;
        private Integer strongOrange;
    }

    @Data
    public static class TopProblemOwner implements Serializable {
        private Integer rank;
        private String owner;
        private Integer problemRuleCount;
        private Integer blockedRuleCount;
        private Integer checkedRuleCount;
        private Integer problemTableCount;
    }
}
