package com.woodpecker.connector.plugin;

import java.util.Map;

import com.woodpecker.common.utils.StringUtils;
import static com.woodpecker.common.ConfigConstants.*;

public class MysqlParameterConverter extends JdbcParameterConverter {

    @Override
    protected String getUrl(Map<String, Object> parameter) {
        String url = String.format("jdbc:mysql://%s:%s/%s",
                parameter.get(HOST),
                parameter.get(PORT),
                parameter.get(DATABASE));
        String properties = (String)parameter.get(PROPERTIES);
        if (StringUtils.isNotEmpty(properties)) {
            url += "?" + properties;
        }

        return url;
    }

}
