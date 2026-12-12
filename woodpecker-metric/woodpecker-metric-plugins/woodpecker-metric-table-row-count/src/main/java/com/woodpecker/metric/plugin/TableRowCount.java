package com.woodpecker.metric.plugin;

import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTable;

import java.util.*;

import static com.woodpecker.common.CommonConstants.TABLE;
import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;

/**
 * 表级别 - 表行数检查
 */
public class TableRowCount extends BaseSingleTable {

    public TableRowCount() {
        super();
    }

    @Override
    public String getName() {
        return "table_row_count";
    }

    @Override
    public String getZhName() {
        return "表行数检查";
    }

    @Override
    public MetricDimension getDimension() {
        return MetricDimension.COMPLETENESS;
    }

    @Override
    public MetricType getType() {
        return MetricType.SINGLE_TABLE;
    }

    @Override
    public boolean isInvalidateItemsCanOutput() {
        return false;
    }

    @Override
    public void prepare(Map<String, String> config) {
        super.prepare(config);
    }

    @Override
    public Map<String, ConfigItem> getConfigMap() {
        configMap.put("table",new ConfigItem("table", "表名", "table", true));
        return configMap;
    }

    @Override
    public ExecuteSql getInvalidateItems(Map<String,String> inputParameter) {
        return null;
    }

    @Override
    public ExecuteSql getActualValue(Map<String,String> inputParameter) {
        String uniqueKey = inputParameter.get(METRIC_UNIQUE_KEY);
        ExecuteSql executeSql = new ExecuteSql();
        executeSql.setResultTable("invalidate_count_" + uniqueKey);
        StringBuilder actualValueSql = new StringBuilder();
        actualValueSql.append("select count(1) as actual_value_").append(uniqueKey).append(" from ${table}");
        if (!filters.isEmpty()) {
            actualValueSql.append(" where ").append(String.join(" and ", filters));
        }

        executeSql.setSql(actualValueSql.toString());
        executeSql.setErrorOutput(false);
        return executeSql;
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Collections.emptyList();
    }

    @Override
    public boolean supportMultiple() {
        return true;
    }

    @Override
    public List<Map<String, Object>> getMetricParameter(Map<String, Object> metricParameter) {
        ArrayList<Map<String, Object>> result = new ArrayList<>();
        String table = String.valueOf(metricParameter.get(TABLE));
        if (StringUtils.isEmpty(table)) {
            return super.getMetricParameter(metricParameter);
        }

        String[] tables = table.split(",");
        if (tables.length == 1) {
            return super.getMetricParameter(metricParameter);
        } else {
            for (String s : tables) {
                Map<String, Object> newMetricParameter = new HashMap<>(metricParameter);
                newMetricParameter.put("table", s);
                result.add(newMetricParameter);
            }
        }

        return result;
    }
}
