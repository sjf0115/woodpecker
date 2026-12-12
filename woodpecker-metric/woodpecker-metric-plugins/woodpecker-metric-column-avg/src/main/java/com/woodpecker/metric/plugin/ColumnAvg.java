package com.woodpecker.metric.plugin;

import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTableColumn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;

/**
 * 字段级别 - 平均值检查
 */
public class ColumnAvg extends BaseSingleTableColumn {

    private static final Logger log = LoggerFactory.getLogger(ColumnAvg.class);

    public ColumnAvg(){
        super();
    }

    @Override
    public String getName() {
        return "column_avg";
    }

    @Override
    public String getZhName() {
        return "平均值检查";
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
        executeSql.setResultTable("invalidate_count_"+uniqueKey);
        StringBuilder actualValueSql = new StringBuilder();
        actualValueSql.append(getConnectorFactory(inputParameter).getMetricScript().avgActualValue(uniqueKey));
        if (!filters.isEmpty()) {
            actualValueSql.append(" where ").append(String.join(" and ", filters));
        }

        executeSql.setSql(actualValueSql.toString());
        executeSql.setErrorOutput(false);
        return executeSql;
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Collections.singletonList(WoodpeckerDataType.NUMERIC_TYPE);
    }
}
