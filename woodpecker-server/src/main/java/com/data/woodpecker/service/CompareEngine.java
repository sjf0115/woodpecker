package com.data.woodpecker.service;

import com.data.woodpecker.entity.DataCompareExecution;
import com.data.woodpecker.entity.DataCompareFieldResult;
import com.data.woodpecker.entity.DataCompareTask;
import com.data.woodpecker.mapper.DataCompareExecutionMapper;
import com.data.woodpecker.mapper.DataCompareFieldResultMapper;
import com.data.woodpecker.mapper.DataCompareTaskMapper;
import com.data.woodpecker.dto.CompareScriptConfig;
import com.data.woodpecker.dto.CompareScriptConfig.CompareSetting;
import com.data.woodpecker.dto.CompareScriptConfig.CompareSide;
import com.google.gson.Gson;
import com.woodpecker.common.entity.ListWithQueryColumn;
import com.woodpecker.common.param.ConnectorResponse;
import com.woodpecker.common.param.ExecuteRequestParam;
import com.woodpecker.connector.api.Executor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 数据对比 Diff 执行引擎。
 *
 * 核心思路：
 * 1. 将 A/B 两侧数据（表模式生成 SELECT，SQL 模式直接使用用户 SQL）包装为两个子查询；
 * 2. 按唯一键对齐（LEFT JOIN + 反向 LEFT JOIN 模拟 FULL OUTER JOIN，Hive/MySQL 通用）；
 * 3. 概况查询统计双侧行数/单侧独有行数，字段级按 Diff 逻辑聚合：
 *    - 等值匹配: count(A != B) / count(A)
 *    - 差值绝对值: SUM(|A - B|) / SUM(A)
 * 4. 可选生成 Diff 明细（最多 1000 行）；
 * 5. 执行结果落库（execution + field_result）。
 *
 * 当前限制：A/B 两侧必须为同一数据源（单条 JOIN SQL 内完成对比）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompareEngine {

    private static final int DETAIL_LIMIT = 1000;

    private final ConnectorManager connectorManager;
    private final DataCompareTaskMapper taskMapper;
    private final DataCompareExecutionMapper executionMapper;
    private final DataCompareFieldResultMapper fieldResultMapper;
    private final Gson gson = new Gson();

    private final AtomicInteger threadIndex = new AtomicInteger(0);

    private final ExecutorService executorPool = new ThreadPoolExecutor(
            2, 2, 60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(200),
            r -> new Thread(r, "compare-engine-" + threadIndex.incrementAndGet()),
            new ThreadPoolExecutor.AbortPolicy());

    @PreDestroy
    public void shutdown() {
        executorPool.shutdown();
    }

    /**
     * 异步提交一次对比执行
     */
    public void submitAsync(Long executionId, DataCompareTask task, CompareScriptConfig config) {
        executorPool.submit(() -> execute(executionId, task, config));
    }

    /**
     * 执行一次对比
     */
    public void execute(Long executionId, DataCompareTask task, CompareScriptConfig config) {
        executionMapper.updateStart(executionId, "RUNNING", LocalDateTime.now());
        taskMapper.updateStatus(task.getId(), "RUNNING");

        String overviewSql = null;
        String onlyTargetSql = null;
        String detailSql = null;
        try {
            CompareSide source = config.getSource();
            CompareSide target = config.getTarget();
            CompareSetting setting = config.getSetting() == null ? new CompareSetting() : config.getSetting();

            String dataSourceId = source.getDatasource_id();
            if (dataSourceId == null || !dataSourceId.equals(target.getDatasource_id())) {
                throw new IllegalStateException("当前执行引擎仅支持 A/B 两侧为同一数据源，请选择相同数据源后重试");
            }
            String type = source.getType();
            boolean mysql = "mysql".equalsIgnoreCase(type);
            String paramJson = connectorManager.buildDataSourceParam(dataSourceId);
            Executor executor = connectorManager.getConnectorFactory(type).getExecutor();

            String dsA = buildDatasetSql(source, mysql);
            String dsB = buildDatasetSql(target, mysql);
            List<String[]> pkPairs = pairFields(source.getPrimary_key(), target.getPrimary_key(), "唯一键");
            List<String[]> equalPairs = pairFields(source.getColumn(), target.getColumn(), "等值匹配字段");
            List<String[]> absPairs = pairFields(source.getThreshold_column(), target.getThreshold_column(), "差值绝对值字段");

            String joinCondition = buildJoinCondition(pkPairs, mysql);

            overviewSql = buildOverviewSql(dsA, dsB, joinCondition, pkPairs, equalPairs, absPairs, mysql);
            onlyTargetSql = buildOnlyTargetSql(dsA, dsB, joinCondition, pkPairs, mysql);

            Map<String, Object> row = queryOneRow(executor, paramJson, type, overviewSql);
            Map<String, Object> onlyTargetRow = queryOneRow(executor, paramJson, type, onlyTargetSql);

            long srcRows = longVal(row, "src_rows");
            long onlySrc = longVal(row, "only_src");
            long matchedRows = longVal(row, "matched_rows");
            long onlyTgt = longVal(onlyTargetRow, "only_tgt");
            long tgtRows = matchedRows + onlyTgt;

            double threshold = setting.getThreshold() == null ? 0.1 : setting.getThreshold();

            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("source_rows", srcRows);
            summary.put("target_rows", tgtRows);
            summary.put("matched_rows", matchedRows);
            summary.put("only_in_source", onlySrc);
            summary.put("only_in_target", onlyTgt);
            summary.put("match_rate", srcRows == 0 ? null : (double) matchedRows / srcRows);

            fieldResultMapper.deleteByExecutionId(executionId);
            boolean allPass = true;

            int idx = 0;
            for (String[] pair : equalPairs) {
                long mismatched = longVal(row, "f_eq" + idx + "_mismatched");
                long matched = Math.max(srcRows - mismatched, 0);
                double ratio = srcRows == 0 ? 0 : (double) mismatched / srcRows;
                boolean pass = ratio <= threshold;
                allPass &= pass;
                insertFieldResult(executionId, pair[0], pair[1], "EQUAL", matched, mismatched, ratio, pass);
                idx++;
            }

            idx = 0;
            for (String[] pair : absPairs) {
                double absDiff = doubleVal(row, "f_abs" + idx + "_diff");
                double srcSum = doubleVal(row, "f_abs" + idx + "_sum");
                double ratio;
                if (srcSum == 0) {
                    ratio = absDiff == 0 ? 0 : 1;
                } else {
                    ratio = absDiff / srcSum;
                }
                boolean pass = ratio <= threshold;
                allPass &= pass;
                insertFieldResult(executionId, pair[0], pair[1], "ABS", null, null, ratio, pass);
                idx++;
            }
            summary.put("pass", allPass);

            String detailJson = null;
            if (!Boolean.FALSE.equals(setting.getDetail_diff_report_output())) {
                detailSql = buildDetailSql(dsA, dsB, joinCondition, pkPairs, equalPairs, absPairs, mysql);
                List<Map<String, Object>> details = queryRows(executor, paramJson, type, detailSql);
                detailJson = gson.toJson(details);
            }

            String compareSql = joinSqls(overviewSql, onlyTargetSql, detailSql);
            executionMapper.updateFinish(executionId, "SUCCESS", null,
                    gson.toJson(summary), detailJson, compareSql, LocalDateTime.now());
            taskMapper.updateStatus(task.getId(), "SUCCESS");
        } catch (Exception e) {
            log.error("compare execution {} error", executionId, e);
            String compareSql = joinSqls(overviewSql, onlyTargetSql, detailSql);
            executionMapper.updateFinish(executionId, "FAILED", truncate(e.getMessage(), 4000),
                    null, null, compareSql, LocalDateTime.now());
            taskMapper.updateStatus(task.getId(), "FAILED");
        }
    }

    // ==================== SQL 生成 ====================

    /**
     * 构造一侧数据集的子查询（含括号）
     */
    String buildDatasetSql(CompareSide side, boolean mysql) {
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

        String tableRef = mysql
                ? "`" + side.getDatabase() + "`.`" + side.getTable() + "`"
                : side.getDatabase() + "." + side.getTable();

        StringBuilder sql = new StringBuilder("SELECT ");
        List<String> colRefs = new ArrayList<>();
        for (String col : cols) {
            colRefs.add(quote(col, mysql));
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
    String buildPartitionCondition(List<String> partitions) {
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
     * 唯一键 JOIN 条件，使用 null-safe 等值 <=>（Hive/MySQL 均支持）
     */
    String buildJoinCondition(List<String[]> pkPairs, boolean mysql) {
        List<String> conditions = new ArrayList<>();
        for (String[] pair : pkPairs) {
            conditions.add(ref("a", pair[0], mysql) + " <=> " + ref("b", pair[1], mysql));
        }
        return String.join(" AND ", conditions);
    }

    /**
     * 概况 + 字段级聚合 SQL（LEFT JOIN，以 A 为基准）
     */
    String buildOverviewSql(String dsA, String dsB, String joinCondition,
                            List<String[]> pkPairs, List<String[]> equalPairs,
                            List<String[]> absPairs, boolean mysql) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) AS src_rows");
        sql.append(", SUM(CASE WHEN ").append(ref("b", pkPairs.get(0)[1], mysql))
                .append(" IS NULL THEN 1 ELSE 0 END) AS only_src");
        sql.append(", SUM(CASE WHEN ").append(ref("b", pkPairs.get(0)[1], mysql))
                .append(" IS NOT NULL THEN 1 ELSE 0 END) AS matched_rows");

        int idx = 0;
        for (String[] pair : equalPairs) {
            sql.append(", SUM(CASE WHEN NOT (").append(ref("a", pair[0], mysql))
                    .append(" <=> ").append(ref("b", pair[1], mysql))
                    .append(") THEN 1 ELSE 0 END) AS f_eq").append(idx).append("_mismatched");
            idx++;
        }
        idx = 0;
        for (String[] pair : absPairs) {
            sql.append(", SUM(ABS(").append(ref("a", pair[0], mysql))
                    .append(" - ").append(ref("b", pair[1], mysql))
                    .append(")) AS f_abs").append(idx).append("_diff");
            sql.append(", SUM(").append(ref("a", pair[0], mysql))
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
    String buildOnlyTargetSql(String dsA, String dsB, String joinCondition,
                              List<String[]> pkPairs, boolean mysql) {
        return "SELECT COUNT(*) AS only_tgt FROM " + dsB + " b LEFT JOIN " + dsA + " a ON "
                + joinCondition + " WHERE " + ref("a", pkPairs.get(0)[0], mysql) + " IS NULL";
    }

    /**
     * Diff 明细 SQL：任一字段不匹配或单侧缺失的行，限制 1000 行
     */
    String buildDetailSql(String dsA, String dsB, String joinCondition,
                          List<String[]> pkPairs, List<String[]> equalPairs,
                          List<String[]> absPairs, boolean mysql) {
        List<String> selectCols = new ArrayList<>();
        selectCols.add("CASE WHEN " + ref("b", pkPairs.get(0)[1], mysql) + " IS NULL THEN 'ONLY_IN_SOURCE'"
                + " WHEN " + ref("a", pkPairs.get(0)[0], mysql) + " IS NULL THEN 'ONLY_IN_TARGET'"
                + " ELSE 'FIELD_DIFF' END AS diff_kind");
        for (int i = 0; i < pkPairs.size(); i++) {
            selectCols.add(ref("a", pkPairs.get(i)[0], mysql) + " AS pk" + i + "_src");
            selectCols.add(ref("b", pkPairs.get(i)[1], mysql) + " AS pk" + i + "_tgt");
        }
        List<String> mismatchConditions = new ArrayList<>();
        mismatchConditions.add(ref("b", pkPairs.get(0)[1], mysql) + " IS NULL");
        int idx = 0;
        for (String[] pair : equalPairs) {
            selectCols.add(ref("a", pair[0], mysql) + " AS f" + idx + "_src");
            selectCols.add(ref("b", pair[1], mysql) + " AS f" + idx + "_tgt");
            mismatchConditions.add("NOT (" + ref("a", pair[0], mysql) + " <=> " + ref("b", pair[1], mysql) + ")");
            idx++;
        }
        idx = 0;
        for (String[] pair : absPairs) {
            selectCols.add(ref("a", pair[0], mysql) + " AS t" + idx + "_src");
            selectCols.add(ref("b", pair[1], mysql) + " AS t" + idx + "_tgt");
            mismatchConditions.add("NOT (" + ref("a", pair[0], mysql) + " <=> " + ref("b", pair[1], mysql) + ")");
            idx++;
        }

        String selectClause = "SELECT " + String.join(", ", selectCols);
        String joinClause = " FROM " + dsA + " a LEFT JOIN " + dsB + " b ON " + joinCondition;
        String mismatchWhere = " WHERE " + String.join(" OR ", mismatchConditions);

        String onlyTargetWhere = " WHERE " + ref("a", pkPairs.get(0)[0], mysql) + " IS NULL";
        String reverseJoinClause = " FROM " + dsB + " b LEFT JOIN " + dsA + " a ON " + joinCondition;

        return "SELECT * FROM (" + selectClause + joinClause + mismatchWhere
                + " UNION ALL " + selectClause + reverseJoinClause + onlyTargetWhere
                + ") detail_t LIMIT " + DETAIL_LIMIT;
    }

    // ==================== 执行与工具 ====================

    private void insertFieldResult(Long executionId, String sourceField, String targetField,
                                   String diffType, Long matched, Long mismatched,
                                   double ratio, boolean pass) {
        DataCompareFieldResult result = new DataCompareFieldResult();
        result.setExecutionId(executionId);
        result.setSourceField(sourceField);
        result.setTargetField(targetField);
        result.setDiffType(diffType);
        result.setMatchedRows(matched);
        result.setMismatchedRows(mismatched);
        result.setDiffRatio(ratio);
        result.setPass(pass);
        fieldResultMapper.insert(result);
    }

    private Map<String, Object> queryOneRow(Executor executor, String paramJson, String type, String sql) throws Exception {
        List<Map<String, Object>> rows = queryRows(executor, paramJson, type, sql);
        return rows.isEmpty() ? Collections.emptyMap() : rows.get(0);
    }

    private List<Map<String, Object>> queryRows(Executor executor, String paramJson, String type, String sql) throws Exception {
        ExecuteRequestParam param = new ExecuteRequestParam();
        param.setType(type);
        param.setDataSourceParam(paramJson);
        param.setScript(sql);
        ConnectorResponse response = executor.queryForList(param);
        if (response != null && ConnectorResponse.Status.ERROR == response.getStatus()) {
            throw new IllegalStateException(response.getErrorMsg());
        }
        Object result = response == null ? null : response.getResult();
        if (result instanceof ListWithQueryColumn) {
            return ((ListWithQueryColumn) result).getResultList();
        }
        return Collections.emptyList();
    }

    private List<String[]> pairFields(List<String> sourceFields, List<String> targetFields, String label) {
        List<String> src = sourceFields == null ? Collections.emptyList() : sourceFields;
        List<String> tgt = targetFields == null ? Collections.emptyList() : targetFields;
        if (src.isEmpty() && tgt.isEmpty()) {
            return Collections.emptyList();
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

    private String quote(String column, boolean mysql) {
        return mysql ? "`" + column + "`" : column;
    }

    private String ref(String alias, String column, boolean mysql) {
        return alias + "." + quote(column, mysql);
    }

    private String joinSqls(String... sqls) {
        List<String> nonNull = new ArrayList<>();
        for (String sql : sqls) {
            if (StringUtils.isNotBlank(sql)) {
                nonNull.add(sql);
            }
        }
        return nonNull.isEmpty() ? null : String.join(";\n\n", nonNull);
    }

    private Object getIgnoreCase(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private long longVal(Map<String, Object> row, String key) {
        Object value = getIgnoreCase(row, key);
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private double doubleVal(Map<String, Object> row, String key) {
        Object value = getIgnoreCase(row, key);
        if (value == null) {
            return 0d;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0d;
        }
    }

    private String truncate(String message, int maxLength) {
        if (message == null) {
            return null;
        }
        return message.length() <= maxLength ? message : message.substring(0, maxLength);
    }
}
