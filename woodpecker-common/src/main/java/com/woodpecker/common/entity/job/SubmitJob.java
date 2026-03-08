package com.woodpecker.common.entity.job;

import java.util.List;
import java.util.Map;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.woodpecker.common.entity.JobExecutionParameter;
import com.woodpecker.common.enums.TimeoutStrategy;
import lombok.Data;

@Data
@NotNull(message = "SubmitJob cannot be null")
public class SubmitJob {

    @NotBlank(message = "task name cannot be empty")
    private String name;

    private String executePlatformType = "client";

    private Map<String,Object> executePlatformParameter;

    private String engineType = "local";

    private Map<String,Object> engineParameter;

    private JobExecutionParameter parameter;

    private String errorDataStorageType = "";

    private Map<String,Object> errorDataStorageParameter;

    private String validateResultDataStorageType = "";

    private Map<String,Object> validateResultDataStorageParameter;

    private List<NotificationParameter> notificationParameters;

    private Integer retryTimes = 0;

    private Integer retryInterval = 1000;

    private Integer timeout = 3600;

    private TimeoutStrategy timeoutStrategy = TimeoutStrategy.WARN;

    private String tenantCode;

    private String env;

    private boolean languageEn;
}
