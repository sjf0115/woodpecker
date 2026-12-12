package com.woodpecker.engine.executor.config;

import com.woodpecker.common.config.WoodpeckerJobConfig;
import com.woodpecker.common.entity.JobExecutionInfo;
import com.woodpecker.common.exception.WoodpeckerException;
import com.woodpecker.spi.SPI;

import java.util.Map;

@SPI
public interface JobConfigurationBuilder {

    void init(Map<String, String> inputParameter, JobExecutionInfo jobExecutionInfo);

    void buildName();

    void buildEnvConfig();

    void buildSourceConfigs() throws WoodpeckerException;

    void buildTransformConfigs();

    void buildSinkConfigs() throws WoodpeckerException;

    WoodpeckerJobConfig build();
}
