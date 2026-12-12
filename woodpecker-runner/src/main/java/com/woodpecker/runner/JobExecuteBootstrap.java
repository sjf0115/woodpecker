package com.woodpecker.runner;

import com.woodpecker.common.config.Configurations;
import com.woodpecker.common.config.WoodpeckerJobConfig;
import com.woodpecker.common.entity.JobExecutionInfo;
import com.woodpecker.common.entity.JobExecutionRequest;
import com.woodpecker.common.entity.job.SubmitJob;
import com.woodpecker.common.enums.JobType;
import com.woodpecker.common.utils.*;
import com.woodpecker.engine.executor.config.WoodpeckerConfigurationManager;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class JobExecuteBootstrap {

    public static void main(String[] args) {
        if (args.length != 1) {
            log.info("parameter path is null, please check");
            System.exit(1);
        }

        String parameterJson = FileUtils.readFile(args[0]);
        //进行参数解析和构造
        if (StringUtils.isEmpty(parameterJson)) {
            log.info("parameter is null, please check");
            System.exit(1);
        }

        SubmitJob submitJob = JSONUtils.parseObject(parameterJson, SubmitJob.class);
        if (submitJob == null) {
            log.info("parameter parse to submit job error");
            System.exit(1);
        }

        long id = System.currentTimeMillis();
        JobExecutionInfo jobExecutionInfo = new JobExecutionInfo(
                id, submitJob.getName(),
                submitJob.getEngineType(), JSONUtils.toJsonString(submitJob.getEngineParameter()),
                submitJob.getErrorDataStorageType(), JSONUtils.toJsonString(submitJob.getErrorDataStorageParameter()), submitJob.getName() + "_" + id,
                submitJob.getValidateResultDataStorageType(), JSONUtils.toJsonString(submitJob.getValidateResultDataStorageParameter()),
                submitJob.getParameter());

        Map<String,String> inputParameter = new HashMap<>();

        WoodpeckerJobConfig qualityConfig =
                WoodpeckerConfigurationManager.generateConfiguration(JobType.DATA_QUALITY, inputParameter, jobExecutionInfo);

        JobExecutionRequest jobExecutionRequest = new JobExecutionRequest();
        jobExecutionRequest.setJobExecutionName(submitJob.getName());
        jobExecutionRequest.setJobExecutionId(id);
        jobExecutionRequest.setJobExecutionUniqueId(submitJob.getName() + "_" + id);
        jobExecutionRequest.setApplicationParameter(JSONUtils.toJsonString(qualityConfig));
        jobExecutionRequest.setEngineType(submitJob.getEngineType());
        jobExecutionRequest.setEngineParameter(JSONUtils.toJsonString(submitJob.getEngineParameter()));
        jobExecutionRequest.setErrorDataStorageType(submitJob.getErrorDataStorageType());
        jobExecutionRequest.setErrorDataStorageParameter(JSONUtils.toJsonString(submitJob.getErrorDataStorageParameter()));
        jobExecutionRequest.setValidateResultDataStorageType(submitJob.getValidateResultDataStorageType());
        jobExecutionRequest.setValidateResultDataStorageParameter(JSONUtils.toJsonString(submitJob.getValidateResultDataStorageParameter()));
        jobExecutionRequest.setNotificationParameters(JSONUtils.toJsonString(submitJob.getNotificationParameters()));
        jobExecutionRequest.setEn(submitJob.isLanguageEn());
        Configurations configurations = new Configurations(CommonPropertyUtils.getProperties());
        JobRunner jobRunner = new JobRunner(jobExecutionRequest, configurations);
        jobRunner.run();
    }
}
