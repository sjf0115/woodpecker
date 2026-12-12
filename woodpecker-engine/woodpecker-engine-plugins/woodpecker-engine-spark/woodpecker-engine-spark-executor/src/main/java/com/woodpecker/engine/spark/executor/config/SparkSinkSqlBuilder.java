package com.woodpecker.engine.spark.executor.config;

import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.metric.api.ColumnInfo;
import com.woodpecker.metric.api.MetricConstants;

import java.util.ArrayList;
import java.util.List;

public class SparkSinkSqlBuilder {

    public static String getActualValueSql() {

        List<String> columnList = new ArrayList<>();
        for (ColumnInfo columnInfo : MetricConstants.ACTUAL_COLUMN_LIST) {
            if (columnInfo.isNeedSingleQuotation()) {
                columnList.add(StringUtils.wrapperSingleQuotes("${"+columnInfo.getParameterName()+"}") + " as " + columnInfo.getName());
            } else {
                columnList.add("${"+columnInfo.getParameterName()+"}" + " as " + columnInfo.getName());
            }
        }

        return "select " + String.join(", ", columnList) + " from ${actual_table}";
    }

    private static String getBasicSql() {
        List<String> columnList = new ArrayList<>();
        for (ColumnInfo columnInfo : MetricConstants.RESULT_COLUMN_LIST) {

            if (columnInfo.isNeedSingleQuotation()) {
                columnList.add(StringUtils.wrapperSingleQuotes("${"+columnInfo.getParameterName()+"}") + " as " + columnInfo.getName());
            } else {
                columnList.add("${"+columnInfo.getParameterName()+"}" + " as " + columnInfo.getName());
            }

        }

        return "select " + String.join(", ", columnList);
    }

    public static String getDefaultSinkSql() {
        return getBasicSql() + " from ${actual_table} full join ${expected_table}";
    }

    public static String getMultiTableComparisonSinkSql() {
        return getBasicSql()
                + " from ( ${actual_execute_sql} ) tmp1"
                + " join ( ${expected_execute_sql} ) tmp2";
    }

    public static String getProfileValueSql() {

        List<String> columnList = new ArrayList<>();
        List<String> columnValueList = new ArrayList<>();
        for (ColumnInfo columnInfo : MetricConstants.PROFILE_COLUMN_LIST) {

            columnList.add("`"+columnInfo.getName()+"`");

            if ("actual_value".equals(columnInfo.getName())) {
                columnValueList.add("?");
            } else {
                if (columnInfo.isNeedSingleQuotation()) {
                    columnValueList.add(StringUtils.wrapperSingleQuotes("${"+columnInfo.getParameterName()+"}"));
                } else {
                    columnValueList.add("${"+columnInfo.getName()+"}");
                }
            }
        }

        return "INSERT INTO dv_catalog_entity_profile ("
                + String.join(", ", columnList)+") VALUES ("
                + String.join(", ", columnValueList)+ ") ON DUPLICATE KEY UPDATE actual_value = VALUES(actual_value), actual_value_type='${actual_value_type}',update_time=${update_time}";
    }
}
