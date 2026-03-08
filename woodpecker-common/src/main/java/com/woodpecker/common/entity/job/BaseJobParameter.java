package com.woodpecker.common.entity.job;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
@NotNull(message = "JobExecutionParameter cannot be null")
public class BaseJobParameter {

    private String metricType;

    private Map<String,Object> metricParameter;

    private String expectedType = "table_total_rows";

    private Map<String, Object> expectedParameter;

    private String resultFormula = "percentage";

    private String operator = "gt";

    private double threshold = 0;
}
