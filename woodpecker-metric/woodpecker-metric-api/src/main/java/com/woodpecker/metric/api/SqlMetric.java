package com.woodpecker.metric.api;

import com.woodpecker.common.config.CheckResult;
import com.woodpecker.common.entity.ExecuteSql;
import com.woodpecker.common.enums.WoodpeckerDataType;
import com.woodpecker.spi.SPI;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@SPI
public interface SqlMetric {

    String getName();

    String getZhName();

    default String getNameByLanguage(boolean isEn) {
        return isEn ? getName() : getZhName();
    }

    MetricDimension getDimension();

    MetricType getType();

    default MetricLevel getLevel() {
        return MetricLevel.NONE;
    }

    boolean isInvalidateItemsCanOutput();

    /**
     * get invalidate items execute sql
     * @return ExecuteSql
     */
    ExecuteSql getInvalidateItems(Map<String,String> inputParameter);

    /**
     * 获取实际值执行SQL
     * @return ExecuteSql
     */
    ExecuteSql getActualValue(Map<String,String> inputParameter);

    /**
     * get direct actual value execute sql without use view
     * @return ExecuteSql
     */
    default ExecuteSql getDirectActualValue(Map<String,String> inputParameter) {
        return getActualValue(inputParameter);
    }

    /**
     * get actual name
     */
    default String getActualName() {
        return "actual_value";
    }

    default String getActualValueType() {
        return MetricActualValueType.COUNT.getDescription();
    }

    CheckResult validateConfig(Map<String,Object> config);

    Map<String, ConfigItem> getConfigMap();

    void prepare(Map<String,String> config);

    /**
     * get issue description
     * @return issue
     */
    default String getIssue() {
        return "";
    }

    List<WoodpeckerDataType> suitableType();

    default boolean supportMultiple() {
        return false;
    }

    default List<Map<String,Object>> getMetricParameter(Map<String,Object> metricParameter) {
        return Collections.singletonList(metricParameter);
    }

    default MetricDirectionType getDirectionType() {
        return MetricDirectionType.POSITIVE;
    }

    default boolean isCustomSql() {
        return false;
    }
}
