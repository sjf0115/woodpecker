package com.woodpecker.engine.executor.process;

import com.woodpecker.common.config.Configurations;
import com.woodpecker.common.entity.JobExecutionRequest;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.function.Consumer;

public class ShellCommandProcess extends BaseCommandProcess {

    private static final String SH = "sh";

    public ShellCommandProcess(Consumer<List<String>> logHandler,
                               Logger logger,
                               JobExecutionRequest jobExecutionRequest,
                               Configurations configurations){
        super(logHandler, logger, jobExecutionRequest, configurations);
    }

    @Override
    protected String buildCommandFilePath() {
        return String.format("%s/%s.command", jobExecutionRequest.getExecuteFilePath(), jobExecutionRequest.getJobExecutionId());
    }

    @Override
    protected void createCommandFileIfNotExists(String execCommand, String commandFile) throws IOException {
        logger.info("tenant {},job dir:{}" , jobExecutionRequest.getTenantCode(), jobExecutionRequest.getExecuteFilePath());

        if(Files.exists(Paths.get(commandFile))){
            Files.delete(Paths.get(commandFile));
        }

        logger.info("create command file:{}",commandFile);

        StringBuilder sb = new StringBuilder();
        sb.append("#!/bin/sh\n");
        sb.append("BASEDIR=$(cd `dirname $0`; pwd)\n");
        sb.append("cd $BASEDIR\n");

        if (jobExecutionRequest.getEnv() != null) {
            sb.append(jobExecutionRequest.getEnv()).append("\n");
        }

        sb.append("\n");
        sb.append(execCommand);
        logger.info("command : {}", sb);

        // write data to file
        FileUtils.writeStringToFile(new File(commandFile), sb.toString(), StandardCharsets.UTF_8);
    }

    @Override
    protected String commandInterpreter() {
        return SH;
    }
}
