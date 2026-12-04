package com.woodpecker.connector.plugin;

import com.woodpecker.common.enums.DataType;
import com.woodpecker.common.utils.StringUtils;

/**
 * ClickHouse 类型转换器（移植自 profile-platform）
 */
public class ClickHouseTypeConverter extends JdbcTypeConverter {

    @Override
    public DataType convert(String originType) {
        if (StringUtils.isEmpty(originType)) {
            throw new UnsupportedOperationException("sql type id null error");
        }

        switch (originType.toUpperCase()) {
            case "DECIMAL32":
            case "DECIMAL64":
                return DataType.BIG_DECIMAL_TYPE;
            default:
                return super.convert(originType);
        }
    }
}
