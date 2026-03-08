package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.utils.HiveSqlUtils;
import com.woodpecker.connector.api.entity.ResultList;
import lombok.extern.slf4j.Slf4j;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class HiveDialect extends JdbcDialect {

    @Override
    public String getDriver() {
        return "org.apache.hive.jdbc.HiveDriver";
    }

    @Override
    public ResultList getPageFromResultSet(Statement sourceConnectionStatement, ResultSet rs,String sourceTable,  int start, int end) throws SQLException {
        List<Map<String, Object>> resultList = new ArrayList<>();
        String sql = "select * from " + sourceTable +  " LIMIT " + start + ", " + (end-start);
        ResultSet errorDataResultSet = sourceConnectionStatement.executeQuery(sql);
        ResultSetMetaData metaData = rs.getMetaData();
        resultList.add(HiveSqlUtils.getResultObjectMap(errorDataResultSet, metaData));
        return new ResultList(resultList);
    }
}
