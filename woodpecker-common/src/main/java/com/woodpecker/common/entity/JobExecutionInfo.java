package com.woodpecker.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobExecutionInfo {

    private Long id;

    private String name;

    private String engineType;

    private String engineParameter;

    private String errorDataStorageType;

    private String errorDataStorageParameter;

    private String errorDataFileName;

    private String validateResultDataStorageType;

    private String validateResultDataStorageParameter;

    private JobExecutionParameter jobExecutionParameter;
}
