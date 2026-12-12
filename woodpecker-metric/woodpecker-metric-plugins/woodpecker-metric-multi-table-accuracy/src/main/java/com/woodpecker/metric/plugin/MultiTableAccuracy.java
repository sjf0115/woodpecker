package com.woodpecker.metric.plugin;

import java.util.*;

import com.woodpecker.common.config.CheckResult;
import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.api.SqlMetric;
import org.apache.commons.lang3.StringUtils;

import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;

/**
 * 多表级别 - 跨表准确性检查
 */
public class MultiTableAccuracy implements SqlMetric {

    private final StringBuilder sourceTableSql = new StringBuilder("SELECT * FROM ${table}");

    private final StringBuilder targetTableSql = new StringBuilder("SELECT * FROM ${table2}");

    private final StringBuilder invalidateItemsSql = new StringBuilder("SELECT ${table_alias_columns}, ${table2_alias_columns} FROM ");

    @Override
    public String getName() {
        return "multi_table_accuracy";
    }

    @Override
    public String getZhName() {
        return "跨表准确性检查";
    }

    @Override
    public MetricDimension getDimension() {
        return MetricDimension.ACCURACY;
    }

    @Override
    public MetricType getType() {
        return MetricType.MULTI_TABLE_ACCURACY;
    }

    @Override
    public String getActualName() {
        return null;
    }

    @Override
    public String getIssue() {
        return null;
    }

    @Override
    public boolean isInvalidateItemsCanOutput() {
        return true;
    }

    @Override
    public CheckResult validateConfig(Map<String, Object> config) {
        return null;
    }

    @Override
    public void prepare(Map<String, String> config) {
        if (config.containsKey("filter") && StringUtils.isNotBlank(config.get("filter"))) {
            sourceTableSql.append(" WHERE (${filter}) ");
        }

        if (config.containsKey("filter2") && StringUtils.isNotBlank(config.get("filter2"))) {
            targetTableSql.append(" WHERE (${filter2}) ");
        }

        invalidateItemsSql
                .append("(").append(sourceTableSql).append(")").append(" ${table_alias} ")
                .append(" LEFT JOIN ")
                .append("(").append(targetTableSql).append(")").append(" ${table2_alias} ")
                .append("ON ${on_clause} WHERE ${where_clause}");
    }

    @Override
    public Map<String, ConfigItem> getConfigMap() {
        return new HashMap<>();
    }

    @Override
    public ExecuteSql getInvalidateItems(Map<String,String> inputParameter) {
        String uniqueKey = inputParameter.get(METRIC_UNIQUE_KEY);
        ExecuteSql executeSql = new ExecuteSql();
        executeSql.setResultTable("invalidate_items_" + uniqueKey);
        executeSql.setSql(invalidateItemsSql.toString());
        executeSql.setErrorOutput(isInvalidateItemsCanOutput());
        return executeSql;
    }

    @Override
    public ExecuteSql getActualValue(Map<String,String> inputParameter) {
        String uniqueKey = inputParameter.get(METRIC_UNIQUE_KEY);
        ExecuteSql executeSql = new ExecuteSql();
        executeSql.setResultTable("invalidate_count_" + uniqueKey);
        executeSql.setSql("select count(1) as actual_value_" + uniqueKey + " from ${invalidate_items_table}");
        executeSql.setErrorOutput(false);
        return executeSql;
    }

    @Override
    public ExecuteSql getDirectActualValue(Map<String, String> inputParameter) {
        String uniqueKey = inputParameter.get(METRIC_UNIQUE_KEY);
        ExecuteSql executeSql = new ExecuteSql();
        executeSql.setResultTable("invalidate_count_" + uniqueKey);
        executeSql.setSql("select count(1) as actual_value_" + uniqueKey + " from ( " + invalidateItemsSql.toString() + " ) t");
        executeSql.setErrorOutput(false);
        return executeSql;
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Collections.emptyList();
    }
}
