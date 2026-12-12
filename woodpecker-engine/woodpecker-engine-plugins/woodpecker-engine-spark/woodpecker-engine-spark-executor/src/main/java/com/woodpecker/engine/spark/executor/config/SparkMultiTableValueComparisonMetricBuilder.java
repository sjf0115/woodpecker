package com.woodpecker.engine.spark.executor.config;

import com.woodpecker.common.config.SinkConfig;
import com.woodpecker.common.entity.job.BaseJobParameter;
import com.woodpecker.common.exception.WoodpeckerException;
import com.woodpecker.engine.executor.config.MetricParserUtils;
import com.woodpecker.metric.api.SqlMetric;
import com.woodpecker.spi.PluginLoader;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SparkMultiTableValueComparisonMetricBuilder extends BaseSparkConfigurationBuilder {

    @Override
    public void buildTransformConfigs() {
        List<BaseJobParameter> metricJobParameterList = jobExecutionParameter.getMetricParameterList();
        if (CollectionUtils.isNotEmpty(metricJobParameterList)) {
            for (BaseJobParameter parameter : metricJobParameterList) {
                String metricUniqueKey = getMetricUniqueKey(parameter);
                Map<String, String> metricInputParameter = metric2InputParameter.get(metricUniqueKey);

                String metricType = parameter.getMetricType();
                SqlMetric sqlMetric = PluginLoader
                        .getPluginLoader(SqlMetric.class)
                        .getNewPlugin(metricType);

                MetricParserUtils.operateInputParameter(metricInputParameter, sqlMetric, jobExecutionInfo);
            }
        }

        super.buildTransformConfigs();
    }

    @Override
    public void buildSinkConfigs() throws WoodpeckerException {

        List<SinkConfig> sinkConfigs = new ArrayList<>();

        List<BaseJobParameter> metricJobParameterList = jobExecutionParameter.getMetricParameterList();
        if (CollectionUtils.isNotEmpty(metricJobParameterList)) {
            for (BaseJobParameter parameter : metricJobParameterList) {
                String metricUniqueKey = getMetricUniqueKey(parameter);
                Map<String, String> metricInputParameter = metric2InputParameter.get(metricUniqueKey);
                metricInputParameter.put("expected_value", "expected_value");
                metricInputParameter.put("actual_value", "actual_value");

                //get the task data storage parameter
                SinkConfig taskResultSinkConfig = getValidateResultDataSinkConfig(
                        null, SparkSinkSqlBuilder.getMultiTableComparisonSinkSql(), "dv_job_execution_result", metricInputParameter);
                sinkConfigs.add(taskResultSinkConfig);
            }
        }

        configuration.setSinkParameters(sinkConfigs);
    }
}
