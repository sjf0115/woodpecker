package com.woodpecker.metric.plugin;

import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTableColumn;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;

/**
 * 字段级别 - 字段最小长度检查
 */
public class ColumnMinLength extends BaseSingleTableColumn {

    public ColumnMinLength(){
        super();
    }

    @Override
    public String getName() {
        return "column_min_length";
    }

    @Override
    public String getZhName() {
        return "字段最小长度检查";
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
    public void prepare(Map<String, String> config) {
        if (config.containsKey("column")) {
            filters.add("(${column} is not null and ${column} != '')");
        }
        super.prepare(config);
    }

    @Override
    public ExecuteSql getInvalidateItems(Map<String,String> inputParameter) {
       return null;
    }

    @Override
    public ExecuteSql getActualValue(Map<String,String> inputParameter) {
        String uniqueKey = inputParameter.get(METRIC_UNIQUE_KEY);
        ExecuteSql executeSql = new ExecuteSql();
        executeSql.setResultTable("invalidate_count_" + uniqueKey);
        StringBuilder actualValueSql = new StringBuilder();
        actualValueSql.append(getConnectorFactory(inputParameter).getMetricScript().minLengthActualValue(uniqueKey));
        if (!filters.isEmpty()) {
            actualValueSql.append(" where ").append(String.join(" and ", filters));
        }

        executeSql.setSql(actualValueSql.toString());
        executeSql.setErrorOutput(false);
        return executeSql;
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }
}
