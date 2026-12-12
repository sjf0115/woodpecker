package com.woodpecker.engine.executor.config;

import com.woodpecker.common.config.WoodpeckerJobConfig;
import com.woodpecker.common.entity.JobExecutionInfo;
import com.woodpecker.common.entity.JobExecutionParameter;
import com.woodpecker.common.entity.job.BaseJobParameter;
import com.woodpecker.common.enums.JobType;
import com.woodpecker.common.exception.WoodpeckerException;
import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.metric.api.SqlMetric;
import com.woodpecker.spi.PluginLoader;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;

public class WoodpeckerConfigurationManager {

    private static WoodpeckerJobConfig buildDataQualityConfiguration(JobConfigurationBuilder builder) throws WoodpeckerException {
        builder.buildName();
        builder.buildEnvConfig();
        builder.buildSourceConfigs();
        builder.buildTransformConfigs();
        builder.buildSinkConfigs();
        return builder.build();
    }

    public static WoodpeckerJobConfig generateConfiguration(JobType jobType,
            Map<String, String> inputParameter,
            JobExecutionInfo jobExecutionInfo) throws WoodpeckerException {

        if (jobExecutionInfo == null) {
            throw new WoodpeckerException("jobExecutionInfo can not be null");
        }

        if (jobExecutionInfo.getJobExecutionParameter() == null) {
            throw new WoodpeckerException("task parameter can not be null");
        }

        JobExecutionParameter jobExecutionParameter = jobExecutionInfo.getJobExecutionParameter();
        List<BaseJobParameter> jobParameters = jobExecutionParameter.getMetricParameterList();
        if (CollectionUtils.isEmpty(jobParameters)) {
            throw new WoodpeckerException("metric parameter can not be null");
        }

        SqlMetric sqlMetric = null;
        for (BaseJobParameter jobParameter : jobParameters) {
            String metricType = jobParameter.getMetricType();
            if (StringUtils.isEmpty(metricType)) {
                throw new WoodpeckerException("metric type can not be null");
            }

            sqlMetric = PluginLoader
                    .getPluginLoader(SqlMetric.class)
                    .getNewPlugin(metricType);

            if (sqlMetric == null) {
                throw new WoodpeckerException("can not find the metric: " + metricType);
            }
        }

        if (sqlMetric == null) {
            throw new WoodpeckerException("can not find the metric");
        }

        JobConfigurationBuilder builder = PluginLoader
                .getPluginLoader(JobConfigurationBuilder.class)
                .getNewPlugin(jobExecutionInfo.getEngineType() + "_" + sqlMetric.getType().getDescription());

        if (jobType == JobType.DATA_PROFILE) {
            builder = PluginLoader
                    .getPluginLoader(JobConfigurationBuilder.class)
                    .getNewPlugin(jobExecutionInfo.getEngineType() + "_data_profile");
        }

        builder.init(inputParameter, jobExecutionInfo);

        return buildDataQualityConfiguration(builder);
    }

}
