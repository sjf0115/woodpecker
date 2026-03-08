package com.woodpecker.common.utils;

import java.time.LocalDateTime;

/**
 *  logger utils
 */
public class LoggerUtils {

    /**
     * JobExecution Logger's prefix
     */
    public static final String JOB_LOGGER_INFO_PREFIX = "JOB";

    /**
     * JobExecution Logger Thread's name
     */
    public static final String JOB_LOGGER_THREAD_NAME = "JobExecutionLogInfo";

    /**
     * JobExecution Logger Thread's name
     */
    public static final String JOB_UNIQUE_ID_LOG_FORMAT = "[JobExecutionUniqueId=";

    /**
     * JobExecution log info format
     */
    public static final String JOB_LOG_INFO_FORMAT = "JobExecutionLogInfo-%s";

    public static String buildJobExecutionLoggerName(String affix, String taskUniqueId){
        // - [JobExecutionUniqueId=JOB-20220320-LOCAL_SPARK_1521012323213]
        return String.format("%s%s-%s-%s",
                JOB_UNIQUE_ID_LOG_FORMAT,
                affix.toUpperCase(),
                DateUtils.format(LocalDateTime.now(),DateUtils.YYYYMMDD),
                taskUniqueId);
    }
}