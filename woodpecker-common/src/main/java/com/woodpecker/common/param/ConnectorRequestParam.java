package com.woodpecker.common.param;

import lombok.Data;

@Data
public class ConnectorRequestParam {

    private String type;

    protected String dataSourceParam;
}
