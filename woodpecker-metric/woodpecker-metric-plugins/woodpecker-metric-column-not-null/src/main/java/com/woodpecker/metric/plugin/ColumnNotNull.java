package com.woodpecker.metric.plugin;

import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTableColumnNotUseView;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 字段级别 - 非空检查
 */
public class ColumnNotNull extends BaseSingleTableColumnNotUseView {

    public ColumnNotNull(){
        super();
    }

    @Override
    public String getName() {
        return "column_not_null";
    }

    @Override
    public String getZhName() {
        return "非空检查";
    }

    @Override
    public MetricDimension getDimension() {
        return MetricDimension.EFFECTIVENESS;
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
        if (config.containsKey("column")) {
            filters.add(getConnectorFactory(config).getMetricScript().columnNotNull());
        }
        super.prepare(config);
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.NUMERIC_TYPE, WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }
}
