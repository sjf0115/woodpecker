package com.woodpecker.metric.plugin;

import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTableColumnNotUseView;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 字段级别 - 长度检查
 */
public class ColumnLength extends BaseSingleTableColumnNotUseView {

    public ColumnLength(){
        super();

        configMap.put("length",new ConfigItem("length", "长度", "length"));
        configMap.put("comparator",new ConfigItem("comparator", "比较符", "comparator"));

        requiredOptions.add("length");
        requiredOptions.add("comparator");
    }

    @Override
    public String getName() {
        return "column_length";
    }

    @Override
    public String getZhName() {
        return "长度检查";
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

        if (config.containsKey("length") && config.containsKey("comparator") && config.containsKey("column")) {
            filters.add(getConnectorFactory(config).getMetricScript().columnLengthCompare());
        }
        super.prepare(config);
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }
}
