package com.woodpecker.connector.plugin;

import java.util.Map;

import static com.woodpecker.common.ConfigConstants.*;

/**
 * ClickHouse 参数转换器（移植自 profile-platform）
 */
public class ClickHouseParameterConverter extends JdbcParameterConverter {

    @Override
    protected String getUrl(Map<String, Object> parameter) {
        return String.format("jdbc:clickhouse://%s:%s/%s",
                parameter.get(HOST),
                parameter.get(PORT),
                parameter.get(DATABASE));
    }
}
