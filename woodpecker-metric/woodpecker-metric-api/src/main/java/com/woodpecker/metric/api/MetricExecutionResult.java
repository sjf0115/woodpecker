package com.woodpecker.metric.api;

import com.woodpecker.common.exception.WoodpeckerException;
import lombok.Data;
import org.apache.commons.collections4.MapUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

@Data
public class MetricExecutionResult implements Serializable {

    private static final long serialVersionUID = -1L;

    private BigDecimal actualValue;

    private BigDecimal expectedValue;

    private String resultFormula;

    private String operator;

    private BigDecimal threshold;

    private String expectedType;

    private String metricName;

    private String metricDimension;

    private String metricType;

    private String databaseName;

    private String tableName;

    private String columnName;

    public MetricExecutionResult() {
    }

    public MetricExecutionResult(Map<String, Object> dataMap) {
        if (MapUtils.isEmpty(dataMap)) {
            throw new WoodpeckerException("data map is empty");
        }

        if (dataMap.get("actual_value") != null) {
            actualValue = new BigDecimal(String.valueOf(dataMap.get("actual_value")).trim());
        }

        if (dataMap.get("expected_value") != null) {
            expectedValue = new BigDecimal(String.valueOf(dataMap.get("expected_value")).trim());
        }

        if (dataMap.get("result_formula") != null) {
            resultFormula = String.valueOf(dataMap.get("result_formula")).trim();
        }

        if (dataMap.get("operator") != null) {
            operator = String.valueOf(dataMap.get("operator")).trim();
        }

        if (dataMap.get("threshold") != null) {
            threshold = new BigDecimal(String.valueOf(dataMap.get("threshold")).trim());
        }

        if (dataMap.get("metric_name") != null) {
            metricName = String.valueOf(dataMap.get("metric_name")).trim();
        }

        if (dataMap.get("metric_dimension") != null) {
            metricDimension = String.valueOf(dataMap.get("metric_dimension")).trim();
        }

        if (dataMap.get("metric_type") != null) {
            metricType = String.valueOf(dataMap.get("metric_type")).trim();
        }

        if (dataMap.get("database_name") != null) {
            databaseName = String.valueOf(dataMap.get("database_name")).trim();
        }

        if (dataMap.get("table_name") != null) {
            tableName = String.valueOf(dataMap.get("table_name")).trim();
        }

        if (dataMap.get("column_name") != null) {
            columnName = String.valueOf(dataMap.get("column_name")).trim();
        }

        if (dataMap.get("expected_type") != null) {
            expectedType = String.valueOf(dataMap.get("expected_type")).trim();
        }
    }
}