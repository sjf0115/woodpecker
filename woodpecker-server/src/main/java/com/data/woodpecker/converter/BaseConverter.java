package com.data.woodpecker.converter;

import java.util.List;

/**
 * POJO 转换器基接口（MapStruct）
 */
public interface BaseConverter<IN, OUT> {
    OUT convert(IN in);
    List<OUT> convertList(List<IN> inList);
}
