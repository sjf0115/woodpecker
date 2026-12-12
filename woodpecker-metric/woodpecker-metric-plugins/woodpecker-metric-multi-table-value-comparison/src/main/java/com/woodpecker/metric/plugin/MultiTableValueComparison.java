package com.woodpecker.metric.plugin;

import com.woodpecker.common.config.CheckResult;
import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.api.SqlMetric;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 多表级别 - 两表值比对
 */
public class MultiTableValueComparison implements SqlMetric {

    @Override
    public String getName() {
        return "multi_table_value_comparison";
    }

    @Override
    public String getZhName() {
        return "两表值比对";
    }

    @Override
    public MetricDimension getDimension() {
        return MetricDimension.ACCURACY;
    }

    @Override
    public MetricType getType() {
        return MetricType.MULTI_TABLE_VALUE_COMPARISON;
    }

    @Override
    public boolean isInvalidateItemsCanOutput() {
        return false;
    }

    @Override
    public ExecuteSql getInvalidateItems(Map<String,String> inputParameter) {
        return null;
    }

    @Override
    public ExecuteSql getActualValue(Map<String,String> inputParameter) {
        return null;
    }

    @Override
    public CheckResult validateConfig(Map<String, Object> config) {
        return null;
    }

    @Override
    public Map<String, ConfigItem> getConfigMap() {
        return null;
    }

    @Override
    public void prepare(Map<String, String> config) {

    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Collections.emptyList();
    }
}
