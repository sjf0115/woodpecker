package com.woodpecker.metric.plugin.base;

import com.woodpecker.common.config.CheckResult;
import com.woodpecker.common.config.ConfigChecker;
import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.connector.api.ConnectorFactory;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricLevel;
import com.woodpecker.metric.api.SqlMetric;
import com.woodpecker.spi.PluginLoader;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;

/**
 * 单表指标抽象
 */
public abstract class BaseSingleTable implements SqlMetric {

    protected StringBuilder invalidateItemsSql = new StringBuilder("select * from ${table}");

    protected List<String> filters = new ArrayList<>();

    protected HashMap<String,ConfigItem> configMap = new HashMap<>();

    protected Set<String> requiredOptions = new HashSet<>();

    public BaseSingleTable() {
        configMap.put("table",new ConfigItem("table", "表名", "table"));
        configMap.put("filter",new ConfigItem("filter", "过滤条件", "filter"));

        requiredOptions.add("table");
    }

    @Override
    public ExecuteSql getInvalidateItems(Map<String,String> inputParameter) {
        ExecuteSql executeSql = new ExecuteSql();
        executeSql.setResultTable("invalidate_items_" + inputParameter.get(METRIC_UNIQUE_KEY));
        executeSql.setSql(invalidateItemsSql.toString());
        executeSql.setErrorOutput(isInvalidateItemsCanOutput());
        return executeSql;
    }

    @Override
    public ExecuteSql getActualValue(Map<String,String> inputParameter) {
        ExecuteSql executeSql = new ExecuteSql();
        String uniqueKey = inputParameter.get(METRIC_UNIQUE_KEY);
        executeSql.setResultTable("invalidate_count_" + uniqueKey);
        String actualValueSql = "select count(1) as actual_value_"+ uniqueKey +" from ${invalidate_items_table}";
        executeSql.setSql(actualValueSql);
        executeSql.setErrorOutput(false);
        return executeSql;
    }

    @Override
    public CheckResult validateConfig(Map<String, Object> config) {
        return ConfigChecker.checkConfig(config, requiredOptions);
    }

    @Override
    public void prepare(Map<String, String> config) {
        // If the filter condition is an empty string, using String.join may result in SQL syntax errors.
        if (config.containsKey("filter") && StringUtils.isNotBlank(config.get("filter"))) {
            filters.add(config.get("filter"));
        }

        addFiltersIntoInvalidateItemsSql();
    }

    private void addFiltersIntoInvalidateItemsSql() {
        if (!filters.isEmpty()) {
            invalidateItemsSql.append(" where ").append(String.join(" and ", filters));
        }
    }

    @Override
    public MetricLevel getLevel() {
        return MetricLevel.TABLE;
    }

    protected ConnectorFactory getConnectorFactory(Map<String,String> inputParameter) {
        String srcConnectorType = inputParameter.get("src_connector_type");
        return PluginLoader.getPluginLoader(ConnectorFactory.class).getOrCreatePlugin(srcConnectorType);
    }
}