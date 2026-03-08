package com.woodpecker.common.utils;

import static com.woodpecker.common.CommonConstants.COLON;
import static com.woodpecker.common.CommonConstants.DOUBLE_SLASH;
import static com.woodpecker.common.CommonConstants.QUESTION;
import static com.woodpecker.common.CommonConstants.SEMICOLON;
import static com.woodpecker.common.CommonConstants.SINGLE_SLASH;

import com.woodpecker.common.entity.ConnectionInfo;

/**
 * JdbcUrlParser
 */
public class JdbcUrlParser {

    private JdbcUrlParser() {
        throw new IllegalStateException("Utility class");
    }

    public static ConnectionInfo getConnectionInfo(String jdbcUrl, String username, String password) {

        ConnectionInfo connectionInfo = new ConnectionInfo();

        int pos;
        int pos1;
        int pos2;
        String tempUri;

        if (jdbcUrl == null || !jdbcUrl.startsWith("jdbc:") || (pos1 = jdbcUrl.indexOf(COLON, 5)) == -1) {
            return null;
        }

        String type = jdbcUrl.substring(5, pos1);
        String params = "";
        String host = "";
        String database = "";
        String port = "";
        if (((pos2 = jdbcUrl.indexOf(SEMICOLON, pos1)) == -1) && ((pos2 = jdbcUrl.indexOf(QUESTION, pos1)) == -1)) {
            tempUri = jdbcUrl.substring(pos1 + 1);
        } else {
            tempUri = jdbcUrl.substring(pos1 + 1, pos2);
            params = jdbcUrl.substring(pos2 + 1);
        }

        if (tempUri.startsWith(DOUBLE_SLASH)) {
            if ((pos = tempUri.indexOf(SINGLE_SLASH, 2)) != -1) {
                host = tempUri.substring(2, pos);
                database = tempUri.substring(pos + 1);

                if ((pos = host.indexOf(COLON)) != -1) {
                    port = host.substring(pos + 1);
                    host = host.substring(0, pos);
                }
            }
        } else {
            database = tempUri;
        }

        if (StringUtils.isEmpty(database)) {
            return null;
        }

        if (database.contains(QUESTION)) {
            database = database.substring(0, database.indexOf(QUESTION));
        }

        if (database.contains(SEMICOLON)) {
            database = database.substring(0, database.indexOf(SEMICOLON));
        }

        connectionInfo.setType(type);
        connectionInfo.setUrl(jdbcUrl);
        connectionInfo.setHost(host);
        connectionInfo.setPort(port);
        connectionInfo.setDatabase(database);
        connectionInfo.setProperties(params);
        connectionInfo.setAddress("jdbc:" + type + "://" + host + COLON + port);
        connectionInfo.setUser(username);
        connectionInfo.setPassword(password);

        return connectionInfo;
    }
}
