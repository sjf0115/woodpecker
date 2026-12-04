package com.woodpecker.connector.plugin;

/**
 * ClickHouse 动态表单配置构建器（移植自 profile-platform）。
 * 直接复用 JDBC 默认表单：host/port/database/user/password/properties，
 * 其中 password 在父类中已为非必填。
 */
public class ClickHouseConfigBuilder extends JdbcConfigBuilder {
}
