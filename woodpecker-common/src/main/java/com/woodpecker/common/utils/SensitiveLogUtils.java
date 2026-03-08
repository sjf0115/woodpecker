package com.woodpecker.common.utils;

/**
 *  sensitive log Util
 */
public class SensitiveLogUtils {

    /**
     * @param dataSourcePwd data source password
     * @return String
     */
    public static String maskDataSourcePwd(String dataSourcePwd){

        if (StringUtils.isNotEmpty(dataSourcePwd)) {
            dataSourcePwd = "******";
        }
        return dataSourcePwd;
    }

}
