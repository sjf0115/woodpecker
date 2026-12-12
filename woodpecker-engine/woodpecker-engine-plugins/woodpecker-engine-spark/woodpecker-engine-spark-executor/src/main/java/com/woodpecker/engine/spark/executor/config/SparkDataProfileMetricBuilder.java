package com.woodpecker.engine.spark.executor.config;

import com.woodpecker.common.config.SinkConfig;
import com.woodpecker.common.config.enums.SinkType;
import com.woodpecker.common.entity.job.BaseJobParameter;
import com.woodpecker.common.exception.WoodpeckerException;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.woodpecker.common.ConfigConstants.*;

public class SparkDataProfileMetricBuilder extends BaseSparkConfigurationBuilder {

    @Override
    public void buildSinkConfigs() throws WoodpeckerException {
        List<SinkConfig> sinkConfigs = new ArrayList<>();

        List<BaseJobParameter> metricJobParameterList = jobExecutionParameter.getMetricParameterList();
        if (CollectionUtils.isNotEmpty(metricJobParameterList)) {
            for (BaseJobParameter parameter : metricJobParameterList) {
                String metricUniqueKey = getMetricUniqueKey(parameter);
                Map<String, String> metricInputParameter = metric2InputParameter.get(metricUniqueKey);
                metricInputParameter.put(METRIC_UNIQUE_KEY, metricUniqueKey);
                String profileSinkSql = SparkSinkSqlBuilder.getProfileValueSql().replace("${actual_value}",
                        "actual_value_" + metricUniqueKey);

                SinkConfig actualValueSinkConfig = getValidateResultDataSinkConfig(
                        null, profileSinkSql, "dv_catalog_entity_profile", metricInputParameter);
                actualValueSinkConfig.getConfig().put(SAVE_MODE, UPSERT);

                actualValueSinkConfig.setType(SinkType.PROFILE_VALUE.getDescription());
                sinkConfigs.add(actualValueSinkConfig);
            }
        }

        configuration.setSinkParameters(sinkConfigs);
    }
}
