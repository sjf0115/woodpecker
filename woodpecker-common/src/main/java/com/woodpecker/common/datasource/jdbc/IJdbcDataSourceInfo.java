package com.woodpecker.common.datasource.jdbc;

import java.util.Map;

public interface IJdbcDataSourceInfo {

    BaseJdbcDataSourceInfo getDatasourceInfo(Map<String,String> param);
}
