package com.woodpecker.engine.plugin.jdbc;

import com.woodpecker.common.datasource.jdbc.utils.SqlUtils;
import com.woodpecker.common.entity.ListWithQueryColumn;
import com.woodpecker.common.param.ConnectorResponse;
import com.woodpecker.common.param.ExecuteRequestParam;
import com.woodpecker.engine.api.CompareExecutionEngine;
import com.woodpecker.engine.api.entity.CompareEngineContext;
import com.woodpecker.engine.api.entity.CompareResult;
import com.woodpecker.engine.api.entity.CompareScriptConfig.CompareSetting;
import com.woodpecker.engine.api.entity.CompareScriptConfig.CompareSide;
import com.woodpecker.engine.api.entity.ConnectorCapability;
import com.woodpecker.engine.api.entity.FieldCompareResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 同源 SQL 下推对比引擎。
 *
 * 执行流程：
 * 1. supports() 校验 A/B 两侧为同一数据源（本期限制，异构由后续新增引擎实现扩展）；
 * 2. 通过 ConnectorProvider 获取该数据源的能力（Dialect + Executor + 连接参数）；
 * 3. 用该数据源方言组装对比 SQL（概况/仅B侧/明细），路由给该数据源的 Executor 执行；
 * 4. 在引擎内解析聚合列、计算 diff 指标，返回结构化 CompareResult。
 */
@Slf4j
public class JdbcPushDownCompareEngine implements CompareExecutionEngine {

    @Override
    public boolean supports(CompareEngineContext context) {
        if (context == null || context.getConnectorProvider() == null || context.getConfig() == null) {
            return false;
        }
        CompareSide source = context.getConfig().getSource();
        CompareSide target = context.getConfig().getTarget();
        if (source == null || target == null) {
            return false;
        }
        String sourceId = context.getSourceDatasourceId() != null
                ? context.getSourceDatasourceId() : source.getDatasource_id();
        String targetId = context.getTargetDatasourceId() != null
                ? context.getTargetDatasourceId() : target.getDatasource_id();
        return StringUtils.isNotBlank(sourceId) && sourceId.equals(targetId);
    }

    @Override
    public CompareResult execute(CompareEngineContext context) throws Exception {
        CompareSide source = context.getConfig().getSource();
        CompareSide target = context.getConfig().getTarget();
        CompareSetting setting = context.getConfig().getSetting() == null
                ? new CompareSetting() : context.getConfig().getSetting();

        String datasourceId = context.getSourceDatasourceId() != null
                ? context.getSourceDatasourceId() : source.getDatasource_id();
        if (StringUtils.isBlank(datasourceId)) {
            throw new IllegalStateException("数据源不能为空");
        }
        ConnectorCapability capability = context.getConnectorProvider().getCapability(datasourceId);

        CompareSqlAssembler assembler = new CompareSqlAssembler(capability.getDialect());

        String dsA = assembler.buildDatasetSql(source);
        String dsB = assembler.buildDatasetSql(target);
        List<String[]> pkPairs = assembler.pairFields(source.getPrimary_key(), target.getPrimary_key(), "唯一键");
        if (pkPairs.isEmpty()) {
            throw new IllegalStateException("唯一键不能为空");
        }
        List<String[]> equalPairs = assembler.pairFields(source.getColumn(), target.getColumn(), "等值匹配字段");
        List<String[]> absPairs = assembler.pairFields(source.getThreshold_column(), target.getThreshold_column(), "差值绝对值字段");

        String joinCondition = assembler.buildJoinCondition(pkPairs);
        String overviewSql = assembler.buildOverviewSql(dsA, dsB, joinCondition, pkPairs, equalPairs, absPairs);
        String onlyTargetSql = assembler.buildOnlyTargetSql(dsA, dsB, joinCondition, pkPairs);

        List<String> executedSqls = new ArrayList<>();
        checkCancelled(context);
        Map<String, Object> overviewRow = queryOneRow(capability, overviewSql, context);
        executedSqls.add(overviewSql);
        checkCancelled(context);
        Map<String, Object> onlyTargetRow = queryOneRow(capability, onlyTargetSql, context);
        executedSqls.add(onlyTargetSql);

        long srcRows = longVal(overviewRow, "src_rows");
        long onlySrc = longVal(overviewRow, "only_src");
        long matchedRows = longVal(overviewRow, "matched_rows");
        long onlyTgt = longVal(onlyTargetRow, "only_tgt");
        long tgtRows = matchedRows + onlyTgt;

        // 字段级 diff 指标计算（引擎内部列命名约定不外泄）
        List<FieldCompareResult> fieldResults = new ArrayList<>();
        int idx = 0;
        for (String[] pair : equalPairs) {
            long mismatched = longVal(overviewRow, "f_eq" + idx + "_mismatched");
            long matched = Math.max(srcRows - mismatched, 0);
            double ratio = srcRows == 0 ? 0 : (double) mismatched / srcRows;
            fieldResults.add(FieldCompareResult.builder()
                    .sourceField(pair[0]).targetField(pair[1])
                    .diffType(FieldCompareResult.DIFF_TYPE_EQUAL)
                    .matchedRows(matched).mismatchedRows(mismatched)
                    .diffRatio(ratio)
                    .build());
            idx++;
        }
        idx = 0;
        for (String[] pair : absPairs) {
            double absDiff = doubleVal(overviewRow, "f_abs" + idx + "_diff");
            double srcSum = doubleVal(overviewRow, "f_abs" + idx + "_sum");
            double ratio;
            if (srcSum == 0) {
                ratio = absDiff == 0 ? 0 : 1;
            } else {
                ratio = absDiff / srcSum;
            }
            fieldResults.add(FieldCompareResult.builder()
                    .sourceField(pair[0]).targetField(pair[1])
                    .diffType(FieldCompareResult.DIFF_TYPE_ABS)
                    .diffRatio(ratio)
                    .build());
            idx++;
        }

        List<Map<String, Object>> detailRows = Collections.emptyList();
        if (!Boolean.FALSE.equals(setting.getDetail_diff_report_output())) {
            checkCancelled(context);
            String detailSql = assembler.buildDetailSql(dsA, dsB, joinCondition,
                    pkPairs, equalPairs, absPairs, context.getDetailLimit());
            detailRows = queryRows(capability, detailSql, context);
            executedSqls.add(detailSql);
        }

        return CompareResult.builder()
                .sourceRows(srcRows)
                .targetRows(tgtRows)
                .matchedRows(matchedRows)
                .onlyInSource(onlySrc)
                .onlyInTarget(onlyTgt)
                .matchRate(srcRows == 0 ? null : (double) matchedRows / srcRows)
                .fieldResults(fieldResults)
                .detailRows(detailRows)
                .executedSqls(executedSqls)
                .build();
    }

    // ==================== 执行与工具 ====================

    /**
     * 取消检查点：kill 后在各 SQL 之间感知取消，尽早中断后续查询。
     * （JDBC 阻塞读不响应 interrupt 为已知局限，检查点仅能在语句间隙生效）
     */
    private void checkCancelled(CompareEngineContext context) {
        if (context != null && context.isCancelled()) {
            throw new java.util.concurrent.CancellationException("对比执行已被取消");
        }
    }

    private Map<String, Object> queryOneRow(ConnectorCapability capability, String sql,
                                            CompareEngineContext context) throws Exception {
        List<Map<String, Object>> rows = queryRows(capability, sql, context);
        return rows.isEmpty() ? Collections.emptyMap() : rows.get(0);
    }

    /**
     * 将方言 SQL 提交给该数据源的 Executor 执行（单源原子执行）。
     *
     * 执行前把本次执行的 Statement 持有器发布到 {@link SqlUtils} 的线程本地，
     * 使底层 {@code SqlUtils.query} 走可中断路径捕获真实 JDBC Statement；
     * kill 线程据此调用 {@link Statement#cancel()} 中断阻塞查询（finally 清理线程本地，避免线程池复用汄漏）。
     */
    private List<Map<String, Object>> queryRows(ConnectorCapability capability, String sql,
                                                CompareEngineContext context) throws Exception {
        ExecuteRequestParam param = new ExecuteRequestParam();
        param.setType(capability.getType());
        param.setDataSourceParam(capability.getDataSourceParam());
        param.setScript(sql);

        AtomicReference<Statement> holder = context == null ? null : context.getCurrentStatement();
        if (holder != null) {
            SqlUtils.publishStatementHolder(holder);
        }
        ConnectorResponse response;
        try {
            response = capability.getExecutor().queryForList(param);
        } finally {
            if (holder != null) {
                SqlUtils.clearStatementHolder();
                holder.set(null);
            }
        }
        if (response != null && ConnectorResponse.Status.ERROR == response.getStatus()) {
            throw new IllegalStateException(response.getErrorMsg());
        }
        Object result = response == null ? null : response.getResult();
        if (result instanceof ListWithQueryColumn) {
            return ((ListWithQueryColumn) result).getResultList();
        }
        return Collections.emptyList();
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
}
