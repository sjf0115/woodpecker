package com.woodpecker.connector.api;

import com.woodpecker.common.enums.DataType;

public interface TypeConverter {

    DataType convert(String originType);

    String convertToOriginType(DataType dataType);
}
