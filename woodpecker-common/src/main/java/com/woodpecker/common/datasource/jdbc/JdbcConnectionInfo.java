package com.woodpecker.common.datasource.jdbc;

import com.woodpecker.common.utils.Md5Utils;
import com.woodpecker.common.utils.StringUtils;
import lombok.Data;

@Data
public class JdbcConnectionInfo {

    /**
     * user
     */
    protected String user;

    /**
     * user password
     */
    protected String password;

    /**
     * data source address
     */
    private String host;

    /**
     * datasource port
     */
    private String port;

    /**
     * catalog name
     */
    private String catalog;

    /**
     * database name
     */
    private String database;

    /**
     * schema name
     */
    private String schema;

    /**
     * properties
     */
    private String properties;

    @Override
    public String toString() {
        return host.trim() +
                "&" + port +
                "&" + getOrEmpty(catalog) +
                "&" + getOrEmpty(database) +
                "&" + getOrEmpty(user) +
                "&" + getOrEmpty(password) +
                "&" + properties;
    }

    private String getOrEmpty(String keyword) {
        return StringUtils.isNotEmpty(keyword)? keyword.trim() : "";
    }

    public String getUniqueKey() {
        return Md5Utils.getMd5(toString(), false);
    }
}
