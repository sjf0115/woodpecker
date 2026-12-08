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

    /**
     * ClickHouse 不支持 <=> 操作符，用 IS NULL 组合模拟 null-safe 等值
     */
    @Override
    public String nullSafeEqual(String left, String right) {
        return "(" + left + " = " + right
                + " OR (" + left + " IS NULL AND " + right + " IS NULL))";
    }
}
