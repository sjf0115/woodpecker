package com.woodpecker.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MappingColumn
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MappingColumn {

    private String column;

    private String operator;

    private String column2;
}
