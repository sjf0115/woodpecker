package com.woodpecker.common.entity.job;

import com.woodpecker.common.entity.MappingColumn;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 *  data reconciliation job parameter, only contains base parameter
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DataReconciliationJobParameter extends BaseJobParameter {

    private String metricType = "multi_table_accuracy";

    private Map<String,Object> metricParameter2;

    private List<MappingColumn> mappingColumns;
}
