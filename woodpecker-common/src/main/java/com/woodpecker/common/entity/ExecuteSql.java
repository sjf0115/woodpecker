package com.woodpecker.common.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ExecuteSql {

    private String sql;

    private String resultTable;

    private boolean isErrorOutput;

    public ExecuteSql(String sql, String resultTable) {
        this.sql = sql;
        this.resultTable = resultTable;
        isErrorOutput = false;
    }
}
