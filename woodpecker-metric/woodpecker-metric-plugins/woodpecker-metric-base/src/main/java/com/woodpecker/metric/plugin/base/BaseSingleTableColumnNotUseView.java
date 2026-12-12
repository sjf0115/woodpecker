package com.woodpecker.metric.plugin.base;

import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricLevel;

import java.util.Map;

import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;

public abstract class BaseSingleTableColumnNotUseView extends BaseSingleTable {

    public BaseSingleTableColumnNotUseView() {
        super();
        configMap.put("column",new ConfigItem("column", "列名", "column"));
        requiredOptions.add("column");
    }

    @Override
    public Map<String, ConfigItem> getConfigMap() {
        return configMap;
    }

    @Override
    public MetricLevel getLevel() {
        return MetricLevel.COLUMN;
    }

    @Override
    public boolean isInvalidateItemsCanOutput() {
        return false;
    }

    @Override
    public ExecuteSql getDirectActualValue(Map<String, String> inputParameter) {
        ExecuteSql executeSql = new ExecuteSql();
        String uniqueKey = inputParameter.get(METRIC_UNIQUE_KEY);
        executeSql.setResultTable("invalidate_count_" + uniqueKey);
        String actualValueSql = "select count(1) as actual_value_"+ uniqueKey +" from ( " + invalidateItemsSql.toString() + " ) t";
        executeSql.setSql(actualValueSql);
        executeSql.setErrorOutput(false);
        return executeSql;
    }
}
