package com.woodpecker.common.entity;

import com.woodpecker.common.entity.job.BaseJobParameter;
import lombok.Data;

import java.util.List;
import javax.validation.constraints.NotNull;

@Data
@NotNull(message = "JobExecutionParameter cannot be null")
public class JobExecutionParameter {

    private ConnectorParameter connectorParameter;

    private ConnectorParameter connectorParameter2;

    private List<BaseJobParameter> metricParameterList;
}
