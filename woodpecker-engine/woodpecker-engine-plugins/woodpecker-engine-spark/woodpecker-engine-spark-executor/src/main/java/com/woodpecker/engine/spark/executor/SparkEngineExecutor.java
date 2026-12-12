package com.woodpecker.engine.spark.executor;

import com.woodpecker.common.config.Configurations;
import com.woodpecker.common.config.WoodpeckerJobConfig;
import com.woodpecker.common.entity.JobExecutionRequest;
import com.woodpecker.common.entity.ProcessResult;
import com.woodpecker.common.utils.FileUtils;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.common.utils.LoggerUtils;
import com.woodpecker.engine.executor.base.AbstractYarnEngineExecutor;
import com.woodpecker.engine.executor.process.ShellCommandProcess;
import com.woodpecker.engine.spark.executor.parameter.SparkArgsUtils;
import com.woodpecker.engine.spark.executor.parameter.SparkParameters;
import com.woodpecker.engine.spark.executor.utils.StringUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

public class SparkEngineExecutor extends AbstractYarnEngineExecutor {

    /**
     * spark2 command
     */
    private static final String SPARK2_COMMAND = "${SPARK_HOME2}/bin/spark-submit";

    private Configurations configurations;

    @Override
    public void init(JobExecutionRequest jobExecutionRequest, Logger logger, Configurations configurations) throws Exception {

        String threadLoggerInfoName = String.format(LoggerUtils.JOB_LOG_INFO_FORMAT, jobExecutionRequest.getJobExecutionUniqueId());
        Thread.currentThread().setName(threadLoggerInfoName);

        this.jobExecutionRequest = jobExecutionRequest;
        this.logger = logger;
        this.shellCommandProcess = new ShellCommandProcess(this::logHandle,
                logger, jobExecutionRequest, configurations);
        this.configurations = configurations;
    }

    @Override
    public void execute() throws Exception {
        try {
            this.processResult = shellCommandProcess.run(buildCommand());
            logger.info("process result: "+ JSONUtils.toJsonString(this.processResult));
        } catch (Exception e) {
            logger.error("yarn process failure", e);
            throw e;
        }
    }

    @Override
    public void after() throws Exception {

    }

    @Override
    public ProcessResult getProcessResult() {
        return this.processResult;
    }

    @Override
    public JobExecutionRequest getTaskRequest() {
        return this.jobExecutionRequest;
    }

    @Override
    protected String buildCommand() {

        SparkParameters sparkParameters = JSONUtils.parseObject(jobExecutionRequest.getEngineParameter(), SparkParameters.class);
        assert sparkParameters != null;

        String basePath = System.getProperty("user.dir").replace(File.separator + "bin", File.separator + "libs");
        sparkParameters.setMainJar(basePath + File.separator + configurations.getString("data.quality.jar.name"));

        String pluginDir = basePath.endsWith("libs") ?
                basePath.replace("libs","plugins") + File.separator + "spark":
                basePath + File.separator + "plugins" + File.separator + "spark";

        logger.info("spark engine plugin dir : {}", pluginDir);

        if (FileUtils.isExist(pluginDir)) {
            List<String> filePathList = FileUtils.getFileList(pluginDir);
            if (CollectionUtils.isNotEmpty(filePathList)) {
                String jars = sparkParameters.getJars();
                if (StringUtils.isEmpty(jars)) {
                    jars = " --jars " + String.join(",", filePathList);
                } else {
                    if(jars.trim().contains("--jars")) {
                        jars += " " + String.join(",", filePathList);
                    } else {
                        filePathList.add(jars);
                        jars = " --jars " + String.join(",", filePathList);
                    }
                }

                sparkParameters.setJars(jars);
            }
        }

        WoodpeckerJobConfig configuration =
                JSONUtils.parseObject(jobExecutionRequest.getApplicationParameter(), WoodpeckerJobConfig.class);

        sparkParameters.setMainArgs("\""
                + Base64.getEncoder().encodeToString(Objects.requireNonNull(JSONUtils.toJsonString(configuration)).getBytes()) + "\"");

        sparkParameters.setMainClass("com.woodpecker.engine.spark.executor.SparkWoodpeckerBootstrap");

        String others = sparkParameters.getOthers();
        if (StringUtils.isNotEmpty(others)) {
            others += " --conf spark.yarn.tags="+ jobExecutionRequest.getJobExecutionUniqueId();
        } else {
            others = " --conf spark.yarn.tags="+ jobExecutionRequest.getJobExecutionUniqueId();
        }

        sparkParameters.setOthers(others);

        List<String> args = new ArrayList<>();

        args.add(SPARK2_COMMAND);

        args.addAll(SparkArgsUtils.buildArgs(sparkParameters));

        String command = String.join(" ", args);

        logger.info("data quality task command: {}", command);

        return command;
    }
}
