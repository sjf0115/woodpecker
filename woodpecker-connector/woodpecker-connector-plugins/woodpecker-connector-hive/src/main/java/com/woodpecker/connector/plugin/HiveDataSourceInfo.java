package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;

import java.util.Map;

public class HiveDataSourceInfo extends BaseJdbcDataSourceInfo {

    public HiveDataSourceInfo(Map<String,String> param) {
        super(param);
    }

    @Override
    public String getAddress() {
        StringBuilder address = new StringBuilder();
        address.append("jdbc:hive2://");
        String port = getPort();
        for (String host : getHost().split(",")) {
            address.append(String.format("%s:%s,", host, port));
        }
        address.deleteCharAt(address.length() - 1);
        return address.toString();
    }

    @Override
    public String getDriverClass() {
        return "org.apache.hive.jdbc.HiveDriver";
    }

    @Override
    public String getType() {
        return "hive";
    }

    @Override
    protected String getSeparator() {
        return ";";
    }

}
