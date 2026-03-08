package com.woodpecker.connector.plugin;

import com.woodpecker.common.utils.StringUtils;

import java.util.Map;

import static com.woodpecker.common.ConfigConstants.*;

public class HiveParameterConverter extends JdbcParameterConverter {

    @Override
    protected String getUrl(Map<String, Object> parameter) {
        StringBuilder address = new StringBuilder();
        address.append("jdbc:hive2://");
        Object port = parameter.get(PORT);
        for (String host : parameter.get(HOST).toString().split(",")) {
            address.append(String.format("%s:%s,", host, port));
        }
        address.deleteCharAt(address.length() - 1);
        address.append("/").append(parameter.get(DATABASE));
        String properties = (String) parameter.get(PROPERTIES);
        if (StringUtils.isNotEmpty(properties)) {
            address.append(";").append(properties);
        }
        return address.toString();
    }

}
