package com.woodpecker.metric.plugin;

import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTableColumnNotUseView;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 字段级别 - 值范围检查
 */
public class ColumnValueBetween extends BaseSingleTableColumnNotUseView {

    public ColumnValueBetween(){
        super();

        configMap.put("min",new ConfigItem("min", "最小值", "min"));
        configMap.put("max",new ConfigItem("max", "最大值", "max"));
    }

    @Override
    public String getName() {
        return "column_value_between";
    }

    @Override
    public String getZhName() {
        return "值范围检查";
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
        return true;
    }

    @Override
    public void prepare(Map<String, String> config) {

        if (config.containsKey("min")) {
            filters.add(getConnectorFactory(config).getMetricScript().columnGteMin());
        }

        if (config.containsKey("max")) {
            filters.add(getConnectorFactory(config).getMetricScript().columnLteMax());
        }

        super.prepare(config);
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.NUMERIC_TYPE, WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }
}
