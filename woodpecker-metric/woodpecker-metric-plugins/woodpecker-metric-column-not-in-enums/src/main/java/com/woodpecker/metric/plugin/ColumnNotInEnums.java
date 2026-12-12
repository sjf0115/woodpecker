package com.woodpecker.metric.plugin;

import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.ConfigItem;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricDirectionType;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTableColumnNotUseView;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 字段级别 - 枚举值[不在]检查
 */
public class ColumnNotInEnums extends BaseSingleTableColumnNotUseView {

    public ColumnNotInEnums(){
        super();
        configMap.put("enum_list",new ConfigItem("enum_list", "枚举值列表", "enum_list"));

        requiredOptions.add("enum_list");
    }

    @Override
    public String getName() {
        return "column_not_in_enums";
    }

    @Override
    public String getZhName() {
        return "枚举值[不在]检查";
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
        if (config.containsKey("enum_list") && config.containsKey("column")) {
            filters.add(getConnectorFactory(config).getMetricScript().columnNotInEnums());
        }
        super.prepare(config);
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.NUMERIC_TYPE, WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }

    @Override
    public MetricDirectionType getDirectionType() {
        return MetricDirectionType.NEGATIVE;
    }

}
