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
 * 自定义指标 - 及时性检查
 */
public class Freshness extends BaseSingleTableColumnNotUseView {

    public Freshness(){
        configMap.put("begin_time",new ConfigItem("begin_time", "开始时间", "begin_time"));
        configMap.put("deadline_time",new ConfigItem("deadline_time", "结束时间", "deadline_time"));
        configMap.put("datetime_format",new ConfigItem("datetime_format", "时间格式", "datetime_format"));

        requiredOptions.add("begin_time");
        requiredOptions.add("deadline_time");
        requiredOptions.add("datetime_format");
    }

    @Override
    public String getName() {
        return "freshness";
    }

    @Override
    public String getZhName() {
        return "及时性检查";
    }

    @Override
    public MetricDimension getDimension() {
        return MetricDimension.TIMELINESS;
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

        if (config.containsKey("column") && config.containsKey("datetime_format") && config.containsKey("deadline_time") && config.containsKey("begin_time")) {
            filters.add(getConnectorFactory(config).getMetricScript().timeBetweenWithFormat());
        }
        super.prepare(config);
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.NUMERIC_TYPE, WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }
}
