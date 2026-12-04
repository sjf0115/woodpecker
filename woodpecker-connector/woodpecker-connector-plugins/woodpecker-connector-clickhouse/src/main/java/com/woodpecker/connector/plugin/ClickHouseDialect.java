package com.woodpecker.connector.plugin;

/**
 * ClickHouse 方言（移植自 profile-platform）
 */
public class ClickHouseDialect extends JdbcDialect {

    @Override
    public String getDriver() {
        return "ru.yandex.clickhouse.ClickHouseDriver";
    }

    @Override
    public String quoteIdentifier(String entity) {
        return "`" + entity + "`";
    }

    @Override
    public String getQuoteIdentifier() {
        return "`";
    }
}
