package com.woodpecker.metric.plugin;

import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.connector.api.ConnectorFactory;
import com.woodpecker.metric.api.MetricActualValueType;
import com.woodpecker.metric.api.MetricDimension;
import com.woodpecker.metric.api.MetricType;
import com.woodpecker.metric.plugin.base.BaseSingleTableColumn;
import com.woodpecker.spi.PluginLoader;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;

/**
 * 字段级别 - 数据分布检查
 */
public class ColumnHistogram extends BaseSingleTableColumn {

    public ColumnHistogram(){
        super();
    }

    @Override
    public String getName() {
        return "column_histogram";
    }

    @Override
    public String getZhName() {
        return "数据分布检查";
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
        executeSql.setResultTable("invalidate_count_" + uniqueKey);
        StringBuilder actualValueSql = new StringBuilder();

        String engineType = inputParameter.get("engine_type");
        String where = "";
        switch (engineType){
            case "spark":
                if (!filters.isEmpty()) {
                    where = " where " + String.join(" and ", filters);
                }
                actualValueSql.append(getConnectorFactory().getMetricScript().histogramActualValue(uniqueKey,where));
                break;
            case "local":
                if (!filters.isEmpty()) {
                    where = " where " + String.join(" and ", filters);
                }
                actualValueSql.append(getConnectorFactory(inputParameter).getMetricScript().histogramActualValue(uniqueKey,where));
                break;
            default:
                break;
        }

        executeSql.setSql(actualValueSql.toString());
        executeSql.setErrorOutput(false);
        return executeSql;
    }

    @Override
    public String getActualValueType() {
        return MetricActualValueType.LIST.getDescription();
    }

    @Override
    public List<WoodpeckerDataType> suitableType() {
        return Arrays.asList(WoodpeckerDataType.NUMERIC_TYPE, WoodpeckerDataType.STRING_TYPE, WoodpeckerDataType.DATE_TIME_TYPE);
    }

    private ConnectorFactory getConnectorFactory() {
        return PluginLoader.getPluginLoader(ConnectorFactory.class).getOrCreatePlugin("spark");
    }
}
