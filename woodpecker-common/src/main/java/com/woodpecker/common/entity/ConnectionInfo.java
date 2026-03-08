package com.woodpecker.common.entity;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

import static com.woodpecker.common.ConfigConstants.*;

/**
 * ConnectionInfo
 */
@Data
public class ConnectionInfo {

    private String type;

    private String url;

    private String host;

    private String port;

    private String driverName;

    private String catalog;

    private String database;

    private String schema;

    private String properties;

    private String address;

    private String user;

    private String password;

    private Map<String,Object> allConfigMap = new HashMap<>();

    @Override
    public String toString() {
        return "JdbcInfo{"
                + "host='" + host + '\''
                + ", port='" + port + '\''
                + ", driverName='" + driverName + '\''
                + ", database='" + database + '\''
                + ", properties='" + properties + '\''
                + ", address='" + address + '\''
                + '}';
    }

    public Map<String, Object> configMap() {
        return this.allConfigMap;
    }

    public void setConfig(Map<String, Object> configMap) {
        this.database = (String)configMap.get(DATABASE);
        this.password = (String)configMap.get(PASSWORD);
        this.host = (String)configMap.get(HOST);
        this.port = (String)configMap.get(PORT);
        this.user = (String)configMap.get(USER);
        this.properties = (String)configMap.get(PROPERTIES);
        this.catalog = (String)configMap.get(CATALOG);
        this.schema =  (String)configMap.get(SCHEMA);

        this.allConfigMap.putAll(configMap);
    }
}
