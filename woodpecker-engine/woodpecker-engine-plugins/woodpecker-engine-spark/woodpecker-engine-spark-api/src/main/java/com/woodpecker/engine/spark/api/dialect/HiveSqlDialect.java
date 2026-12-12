package com.woodpecker.engine.spark.api.dialect;

import lombok.extern.slf4j.Slf4j;
import org.apache.spark.sql.jdbc.JdbcDialect;

@Slf4j
public class HiveSqlDialect extends JdbcDialect {
    @Override
    public boolean canHandle(String url) {
        return url.startsWith("jdbc:hive2");
    }

    @Override
    public String quoteIdentifier(String colName) {
        log.info(colName);
        if(colName.contains(".")){
            String colName1 = colName.substring(colName.indexOf(".") + 1);
            return "`"+colName1+"`";
        }
        return  "`"+colName+"`";
    }
}
