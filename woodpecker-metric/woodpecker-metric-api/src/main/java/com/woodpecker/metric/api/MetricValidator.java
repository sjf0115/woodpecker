package com.woodpecker.metric.api;

import com.woodpecker.common.enums.OperatorType;
import com.woodpecker.spi.PluginLoader;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;

import static com.woodpecker.common.enums.OperatorType.EQ;

public class MetricValidator {

    /**
     * It is used to judge whether the result of the data quality task is failed
     * @return boolean
     */
    public static boolean isSuccess(MetricExecutionResult executionResult) {

        BigDecimal actualValue = executionResult.getActualValue();
        BigDecimal expectedValue = executionResult.getExpectedValue();

        OperatorType operatorType = OperatorType.of(StringUtils.trim(executionResult.getOperator()));
        ResultFormula resultFormula = PluginLoader.getPluginLoader(ResultFormula.class)
                .getOrCreatePlugin(executionResult.getResultFormula());

        return getCompareResult(operatorType,
                resultFormula.getResult(actualValue, expectedValue),
                executionResult.getThreshold());
    }

    public static BigDecimal getQualityScore(MetricExecutionResult executionResult, boolean isSuccess) {
        BigDecimal actualValue = executionResult.getActualValue();
        BigDecimal expectedValue = executionResult.getExpectedValue();

        ResultFormula resultFormula = PluginLoader.getPluginLoader(ResultFormula.class)
                .getOrCreatePlugin(executionResult.getResultFormula());
        SqlMetric metric = PluginLoader.getPluginLoader(SqlMetric.class)
                .getOrCreatePlugin(executionResult.getMetricName());

        return resultFormula.getScore(actualValue, expectedValue, isSuccess, metric.getDirectionType());
    }

    private static boolean getCompareResult(OperatorType operatorType, BigDecimal srcValue, BigDecimal targetValue) {
        if (srcValue == null || targetValue == null) {
            return false;
        }

        switch (operatorType) {
            case EQ:
                return srcValue.compareTo(targetValue) == 0;
            case LT:
                return srcValue.compareTo(targetValue) <= -1;
            case LTE:
                return srcValue.compareTo(targetValue) == 0 || srcValue.compareTo(targetValue) <= -1;
            case GT:
                return srcValue.compareTo(targetValue) >= 1;
            case GTE:
                return srcValue.compareTo(targetValue) == 0 || srcValue.compareTo(targetValue) >= 1;
            case NE:
                return srcValue.compareTo(targetValue) != 0;
            default:
                return true;
        }
    }
}
