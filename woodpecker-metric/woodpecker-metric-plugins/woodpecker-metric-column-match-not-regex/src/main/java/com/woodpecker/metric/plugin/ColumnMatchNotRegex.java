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
 * 字段级别 - 正则表达式[不匹配]检查
 */
public class ColumnMatchNotRegex extends BaseSingleTableColumnNotUseView {

    public ColumnMatchNotRegex(){
        super();

        configMap.put("regexp",new ConfigItem("regexp", "正则表达式", "regexp"));

        requiredOptions.add("regexp");
    }

    @Override
    public String getName() {
        return "column_match_not_regex";
    }

    @Override
    public String getZhName() {
        return "正则表达式[不匹配]检查";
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

        if (config.containsKey("table") && config.containsKey("column") && config.containsKey("regexp") ) {
            filters.add(getConnectorFactory(config).getMetricScript().columnNotMatchRegex());
        }
        super.prepare(config);
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }

    @Override
    public MetricDirectionType getDirectionType() {
        return MetricDirectionType.NEGATIVE;
    }
}
