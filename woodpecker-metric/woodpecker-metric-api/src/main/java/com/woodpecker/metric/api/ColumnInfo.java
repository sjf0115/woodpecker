package com.woodpecker.metric.api;

import lombok.Data;

@Data
public class ColumnInfo {

    private String name;

    private String parameterName;

    private boolean needSingleQuotation;

    private boolean needCaseNull;

    public ColumnInfo(String name, boolean needSingleQuotation,boolean needCaseNull) {
        this(name,needSingleQuotation,name,needCaseNull);
    }

    public ColumnInfo(String name, boolean needSingleQuotation,String parameterName,boolean needCaseNull) {
        this.name = name;
        this.needSingleQuotation = needSingleQuotation;
        this.parameterName = parameterName;
        this.needCaseNull = needCaseNull;
    }

}
