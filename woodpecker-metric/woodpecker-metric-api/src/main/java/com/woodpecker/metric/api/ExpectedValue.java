package com.woodpecker.metric.api;

import com.woodpecker.spi.SPI;

import java.util.Map;

@SPI
public interface ExpectedValue {

    /**
     * get value name
     * @return String
     */
    String getName();

    String getZhName();

    default String getNameByLanguage(boolean isEn) {
        return isEn ? getName() : getZhName();
    }

    /**
     * get value type
     * @return String
     */
    String getKey(Map<String,String> inputParameter);

    /**
     * get value execute sql
     * @return String
     */
    String getExecuteSql(Map<String,String> inputParameter);

    /**
     * get output table name
     * @return String
     */
    String getOutputTable(Map<String,String> inputParameter);

    /**
     * need to read actual value from system database
     * @return
     */
    boolean isNeedDefaultDatasource();

    void prepare(Map<String,String> config);

}
