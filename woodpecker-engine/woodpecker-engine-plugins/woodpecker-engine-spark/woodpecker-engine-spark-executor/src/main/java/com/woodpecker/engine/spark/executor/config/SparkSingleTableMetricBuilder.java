package com.woodpecker.engine.spark.executor.config;

import com.woodpecker.common.config.SinkConfig;
import com.woodpecker.common.entity.job.BaseJobParameter;
import com.woodpecker.common.exception.WoodpeckerException;
import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.metric.api.ExpectedValue;
import com.woodpecker.spi.PluginLoader;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.woodpecker.common.ConfigConstants.METRIC_UNIQUE_KEY;
import static com.woodpecker.common.ConfigConstants.UNIQUE_CODE;
import static com.woodpecker.engine.executor.config.MetricParserUtils.generateUniqueCode;

public class SparkSingleTableMetricBuilder extends BaseSparkConfigurationBuilder {

    @Override
    public void buildSinkConfigs() throws WoodpeckerException {
        List<SinkConfig> sinkConfigs = new ArrayList<>();

        List<BaseJobParameter> metricJobParameterList = jobExecutionParameter.getMetricParameterList();
        if (CollectionUtils.isNotEmpty(metricJobParameterList)) {
            for (BaseJobParameter parameter : metricJobParameterList) {
                String metricUniqueKey = getMetricUniqueKey(parameter);
                Map<String, String> metricInputParameter = metric2InputParameter.get(metricUniqueKey);
                metricInputParameter.put(METRIC_UNIQUE_KEY, metricUniqueKey);
                String expectedType = jobExecutionInfo.getEngineType() + "_" + parameter.getExpectedType();
                ExpectedValue expectedValue = PluginLoader
                        .getPluginLoader(ExpectedValue.class)
                        .getNewPlugin(expectedType);

                metricInputParameter.put(UNIQUE_CODE, StringUtils.wrapperSingleQuotes(generateUniqueCode(metricInputParameter)));

                //get the actual value storage parameter
                SinkConfig actualValueSinkConfig = getValidateResultDataSinkConfig(
                        expectedValue, SparkSinkSqlBuilder.getActualValueSql(), "dv_actual_values", metricInputParameter);
                sinkConfigs.add(actualValueSinkConfig);

                String taskSinkSql = SparkSinkSqlBuilder.getDefaultSinkSql();
                if (StringUtils.isEmpty(expectedValue.getOutputTable(metricInputParameter))) {
                    taskSinkSql = taskSinkSql.replaceAll("full join \\$\\{expected_table}","");
                }

                //get the task data storage parameter
                SinkConfig taskResultSinkConfig = getValidateResultDataSinkConfig(
                        expectedValue, taskSinkSql, "dv_job_execution_result", metricInputParameter);
                sinkConfigs.add(taskResultSinkConfig);

                //get the error data storage parameter
                //support file(hdfs/minio/s3)/es
                SinkConfig errorDataSinkConfig = getErrorSinkConfig(metricInputParameter);
                if (errorDataSinkConfig != null) {
                    sinkConfigs.add(errorDataSinkConfig);
                }
            }
        }

        configuration.setSinkParameters(sinkConfigs);
    }

}
