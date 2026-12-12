package com.woodpecker.metric.plugin;

import java.util.*;

import com.woodpecker.common.config.CheckResult;
import com.woodpecker.common.config.ConfigChecker;
import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.api.SqlMetric;

import static com.woodpecker.common.CommonConstants.TABLE;
import static com.woodpecker.common.ConfigConstants.*;
import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;

/**
 * 自定义指标 - 自定义聚合SQL
 */
public class CustomAggregateSql implements SqlMetric {

    private final Set<String> requiredOptions = new HashSet<>();

    private final HashMap<String,ConfigItem> configMap = new HashMap<>();

    public CustomAggregateSql() {
//        configMap.put("database",new ConfigItem("table", "表名", "table"));
        configMap.put("actual_aggregate_sql", new ConfigItem("actual_aggregate_sql","自定义聚合SQL","actual_aggregate_sql"));
//        configMap.put("filter", new ConfigItem("filter", "过滤条件", "filter"));

        requiredOptions.add("actual_aggregate_sql");
//        requiredOptions.add("table");
    }

    @Override
    public String getName() {
        return "custom_aggregate_sql";
    }

    @Override
    public String getZhName() {
        return "自定义聚合SQL";
    }

    @Override
    public MetricDimension getDimension() {
        return MetricDimension.ACCURACY;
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
    public CheckResult validateConfig(Map<String, Object> config) {
        return ConfigChecker.checkConfig(config, requiredOptions);
    }

    @Override
    public void prepare(Map<String, String> config) {

    }

    @Override
    public Map<String, ConfigItem> getConfigMap() {
        return configMap;
    }

    @Override
    public ExecuteSql getInvalidateItems(Map<String,String> inputParameter) {
        return null;
    }

    @Override
    public ExecuteSql getActualValue(Map<String,String> inputParameter) {
        inputParameter.put(ACTUAL_TABLE, inputParameter.get(TABLE));
        String actualAggregateSql = inputParameter.get(ACTUAL_AGGREGATE_SQL);
        if (StringUtils.isNotEmpty(actualAggregateSql)) {
            if (actualAggregateSql.contains("as actual_value")) {
                actualAggregateSql = actualAggregateSql.replace("as actual_value", "as actual_value_" + inputParameter.get(METRIC_UNIQUE_KEY));
            } else if (actualAggregateSql.contains("AS actual_value")) {
                actualAggregateSql = actualAggregateSql.replace("AS actual_value", "as actual_value_" + inputParameter.get(METRIC_UNIQUE_KEY));
            }
        }
        return new ExecuteSql(actualAggregateSql, inputParameter.get(TABLE));
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Collections.emptyList();
    }

    @Override
    public boolean isCustomSql() {
        return true;
    }
}
