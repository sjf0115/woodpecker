package com.woodpecker.metric.plugin;

import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTableColumnNotUseView;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 字段级别 - 唯一性检查
 */
public class ColumnUnique extends BaseSingleTableColumnNotUseView {

    public ColumnUnique(){
        super();
        invalidateItemsSql = new StringBuilder("select ${column} from ${table}");
    }

    @Override
    public String getName() {
        return "column_unique";
    }

    @Override
    public String getZhName() {
        return "唯一性检查";
    }

    @Override
    public MetricDimension getDimension() {
        return MetricDimension.UNIQUENESS;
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

        if (config.containsKey("filter") && StringUtils.isNotBlank(config.get("filter"))) {
            invalidateItemsSql.append(" where ").append(config.get("filter"));
        }

        if (config.containsKey("column")) {
            invalidateItemsSql.append(getConnectorFactory(config).getMetricScript().groupByHavingCountForUnique());
        }

    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.NUMERIC_TYPE, WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }
}
