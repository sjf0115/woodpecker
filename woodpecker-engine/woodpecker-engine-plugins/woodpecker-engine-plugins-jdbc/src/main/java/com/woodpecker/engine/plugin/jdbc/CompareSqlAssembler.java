package com.woodpecker.engine.plugin.jdbc;

import com.woodpecker.connector.api.Dialect;
import com.woodpecker.engine.api.entity.CompareScriptConfig.CompareSide;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 方言驱动的对比 SQL 组装器。
 *
 * 核心思路：所有与方言相关的 SQL 片段（标识符引用、表名拼装、null-safe 等值、LIMIT）
 * 均委托给目标数据源的 {@link Dialect}，从而"组装指定数据源方言的 SQL 给指定执行器执行"。
 *
 * SQL 结构（A/B 同源下推）：
 * 1. 将 A/B 两侧数据（表模式生成 SELECT，SQL 模式直接使用用户 SQL）包装为两个子查询；
 * 2. 按唯一键对齐（LEFT JOIN + 反向 LEFT JOIN 模拟 FULL OUTER JOIN，Hive/MySQL/ClickHouse 通用）；
 * 3. 概况查询统计双侧行数/单侧独有行数，字段级按 Diff 逻辑聚合：
 *    - 等值匹配: SUM(NOT (a <=> b))
 *    - 差值绝对值: SUM(ABS(a - b)) / SUM(a)
 * 4. 可选生成 Diff 明细（限制 detailLimit 行）。
 */
public class CompareSqlAssembler {

    private final Dialect dialect;

    public CompareSqlAssembler(Dialect dialect) {
        this.dialect = dialect;
    }

    /**
     * 构造一侧数据集的子查询（含括号）
     */
    public String buildDatasetSql(CompareSide side) {
        if ("sql".equalsIgnoreCase(side.getModel())) {
            if (StringUtils.isBlank(side.getSql())) {
                throw new IllegalStateException("SQL 模式的 SQL 语句不能为空");
            }
            String sql = side.getSql().trim();
            while (sql.endsWith(";")) {
                sql = sql.substring(0, sql.length() - 1).trim();
            }
            return "(" + sql + ")";
        }

        // 表模式
        Set<String> cols = new LinkedHashSet<>();
        addAllIfNotNull(cols, side.getPrimary_key());
        addAllIfNotNull(cols, side.getColumn());
        addAllIfNotNull(cols, side.getThreshold_column());
        if (cols.isEmpty()) {
            throw new IllegalStateException("表模式对比字段不能为空");
        }

        String tableRef = dialect.getFullQualifiedTableName(side.getDatabase(), null, side.getTable(), true);

        StringBuilder sql = new StringBuilder("SELECT ");
        List<String> colRefs = new ArrayList<>();
        for (String col : cols) {
            colRefs.add(dialect.quoteIdentifier(col));
        }
        sql.append(String.join(", ", colRefs));
        sql.append(" FROM ").append(tableRef);

        List<String> conditions = new ArrayList<>();
        String partitionCond = buildPartitionCondition(side.getPartition());
        if (partitionCond != null) {
            conditions.add(partitionCond);
        }
        if (StringUtils.isNotBlank(side.getWhere())) {
            conditions.add("(" + side.getWhere().trim() + ")");
        }
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        return "(" + sql + ")";
    }

    /**
     * 分区表达式列表 → WHERE 条件。
     * 单项形如 date=20201016/hour=10 → (date='20201016' AND hour='10')，多项之间 OR。
     */
    public String buildPartitionCondition(List<String> partitions) {
        if (partitions == null || partitions.isEmpty()) {
            return null;
        }
        List<String> orClauses = new ArrayList<>();
        for (String partition : partitions) {
            if (StringUtils.isBlank(partition)) {
                throw new IllegalStateException("分区表达式不能为空，分区表至少选择一个分区");
            }
            List<String> andClauses = new ArrayList<>();
            for (String kv : partition.trim().split("/")) {
                if (StringUtils.isBlank(kv)) {
                    continue;
                }
                int eq = kv.indexOf('=');
                if (eq <= 0 || eq == kv.length() - 1) {
                    throw new IllegalStateException("非法分区表达式: " + partition + "，应形如 date=20201016/hour=10");
                }
                String key = kv.substring(0, eq).trim();
                String value = kv.substring(eq + 1).trim().replace("'", "''");
                andClauses.add(key + " = '" + value + "'");
            }
            if (andClauses.isEmpty()) {
                throw new IllegalStateException("非法分区表达式: " + partition);
            }
            orClauses.add("(" + String.join(" AND ", andClauses) + ")");
        }
        if (orClauses.isEmpty()) {
            return null;
        }
        return "(" + String.join(" OR ", orClauses) + ")";
    }

    /**
     * 唯一键 JOIN 条件，null-safe 等值由方言决定（MySQL/Hive 为 <=>，ClickHouse 为 IS NULL 组合）
     */
    public String buildJoinCondition(List<String[]> pkPairs) {
        List<String> conditions = new ArrayList<>();
        for (String[] pair : pkPairs) {
            conditions.add(dialect.nullSafeEqual(ref("a", pair[0]), ref("b", pair[1])));
        }
        return String.join(" AND ", conditions);
    }

    /**
     * 概况 + 字段级聚合 SQL（LEFT JOIN，以 A 为基准）
     */
    public String buildOverviewSql(String dsA, String dsB, String joinCondition,
                                   List<String[]> pkPairs, List<String[]> equalPairs,
                                   List<String[]> absPairs) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) AS src_rows");
        sql.append(", SUM(CASE WHEN ").append(ref("b", pkPairs.get(0)[1]))
                .append(" IS NULL THEN 1 ELSE 0 END) AS only_src");
        sql.append(", SUM(CASE WHEN ").append(ref("b", pkPairs.get(0)[1]))
                .append(" IS NOT NULL THEN 1 ELSE 0 END) AS matched_rows");

        int idx = 0;
        for (String[] pair : equalPairs) {
            sql.append(", SUM(CASE WHEN NOT (").append(dialect.nullSafeEqual(ref("a", pair[0]), ref("b", pair[1])))
                    .append(") THEN 1 ELSE 0 END) AS f_eq").append(idx).append("_mismatched");
            idx++;
        }
        idx = 0;
        for (String[] pair : absPairs) {
            sql.append(", SUM(ABS(").append(ref("a", pair[0]))
                    .append(" - ").append(ref("b", pair[1]))
                    .append(")) AS f_abs").append(idx).append("_diff");
            sql.append(", SUM(").append(ref("a", pair[0]))
                    .append(") AS f_abs").append(idx).append("_sum");
            idx++;
        }

        sql.append(" FROM ").append(dsA).append(" a LEFT JOIN ").append(dsB)
                .append(" b ON ").append(joinCondition);
        return sql.toString();
    }

    /**
     * 仅 B 侧存在的行数（反向 LEFT JOIN）
     */
    public String buildOnlyTargetSql(String dsA, String dsB, String joinCondition,
                                     List<String[]> pkPairs) {
        return "SELECT COUNT(*) AS only_tgt FROM " + dsB + " b LEFT JOIN " + dsA + " a ON "
                + joinCondition + " WHERE " + ref("a", pkPairs.get(0)[0]) + " IS NULL";
    }

    /**
     * Diff 明细 SQL：任一字段不匹配或单侧缺失的行，行数限制由方言 LIMIT 子句决定
     */
    public String buildDetailSql(String dsA, String dsB, String joinCondition,
                                 List<String[]> pkPairs, List<String[]> equalPairs,
                                 List<String[]> absPairs, int detailLimit) {
        List<String> selectCols = new ArrayList<>();
        selectCols.add("CASE WHEN " + ref("b", pkPairs.get(0)[1]) + " IS NULL THEN 'ONLY_IN_SOURCE'"
                + " WHEN " + ref("a", pkPairs.get(0)[0]) + " IS NULL THEN 'ONLY_IN_TARGET'"
                + " ELSE 'FIELD_DIFF' END AS diff_kind");
        for (int i = 0; i < pkPairs.size(); i++) {
            selectCols.add(ref("a", pkPairs.get(i)[0]) + " AS pk" + i + "_src");
            selectCols.add(ref("b", pkPairs.get(i)[1]) + " AS pk" + i + "_tgt");
        }
        List<String> mismatchConditions = new ArrayList<>();
        mismatchConditions.add(ref("b", pkPairs.get(0)[1]) + " IS NULL");
        int idx = 0;
        for (String[] pair : equalPairs) {
            selectCols.add(ref("a", pair[0]) + " AS f" + idx + "_src");
            selectCols.add(ref("b", pair[1]) + " AS f" + idx + "_tgt");
            mismatchConditions.add("NOT (" + dialect.nullSafeEqual(ref("a", pair[0]), ref("b", pair[1])) + ")");
            idx++;
        }
        idx = 0;
        for (String[] pair : absPairs) {
            selectCols.add(ref("a", pair[0]) + " AS t" + idx + "_src");
            selectCols.add(ref("b", pair[1]) + " AS t" + idx + "_tgt");
            mismatchConditions.add("NOT (" + dialect.nullSafeEqual(ref("a", pair[0]), ref("b", pair[1])) + ")");
            idx++;
        }

        String selectClause = "SELECT " + String.join(", ", selectCols);
        String joinClause = " FROM " + dsA + " a LEFT JOIN " + dsB + " b ON " + joinCondition;
        String mismatchWhere = " WHERE " + String.join(" OR ", mismatchConditions);

        String onlyTargetWhere = " WHERE " + ref("a", pkPairs.get(0)[0]) + " IS NULL";
        String reverseJoinClause = " FROM " + dsB + " b LEFT JOIN " + dsA + " a ON " + joinCondition;

        return "SELECT * FROM (" + selectClause + joinClause + mismatchWhere
                + " UNION ALL " + selectClause + reverseJoinClause + onlyTargetWhere
                + ") detail_t" + dialect.getLimitClause(detailLimit);
    }

    /**
     * A/B 两侧字段列表按下标配对
     */
    public List<String[]> pairFields(List<String> sourceFields, List<String> targetFields, String label) {
        List<String> src = sourceFields == null ? List.of() : sourceFields;
        List<String> tgt = targetFields == null ? List.of() : targetFields;
        if (src.isEmpty() && tgt.isEmpty()) {
            return List.of();
        }
        if (src.size() != tgt.size()) {
            throw new IllegalStateException(label + " A/B 两侧数量不一致");
        }
        List<String[]> pairs = new ArrayList<>();
        for (int i = 0; i < src.size(); i++) {
            if (StringUtils.isBlank(src.get(i)) || StringUtils.isBlank(tgt.get(i))) {
                throw new IllegalStateException(label + "存在空字段名");
            }
            pairs.add(new String[]{src.get(i).trim(), tgt.get(i).trim()});
        }
        return pairs;
    }

    private void addAllIfNotNull(Set<String> cols, List<String> items) {
        if (items != null) {
            for (String item : items) {
                if (StringUtils.isNotBlank(item)) {
                    cols.add(item.trim());
                }
            }
        }
    }

    private String ref(String alias, String column) {
        return alias + "." + dialect.quoteIdentifier(column);
    }
}
