package com.woodpecker.common.datasource.jdbc.utils;

import com.alibaba.druid.sql.SQLUtils;
import com.woodpecker.common.entity.ListWithQueryColumn;
import com.woodpecker.common.entity.QueryColumn;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;

@Slf4j
public class HiveSqlUtils {

    private static final int DEFAULT_LIMIT = 1000;

    public static ListWithQueryColumn query(JdbcTemplate jdbcTemplate, String sql, int limit) {
        long before = System.currentTimeMillis();
        ListWithQueryColumn listWithQueryColumn = new ListWithQueryColumn();
        if (limit <= 0) {
            jdbcTemplate.setMaxRows(DEFAULT_LIMIT);
        } else {
            jdbcTemplate.setMaxRows(Math.min(limit, DEFAULT_LIMIT));
        }

        List<QueryColumn> queryColumns = new ArrayList<>();
        List<Map<String, Object>> resultList = new ArrayList<>();
        jdbcTemplate.query(sql, rs -> {
            ResultSetMetaData metaData = rs.getMetaData();
            if(CollectionUtils.isEmpty(queryColumns)){
                for (int i = 1; i <= metaData.getColumnCount(); i++) {
                    queryColumns.add(new QueryColumn(metaData.getColumnLabel(i), metaData.getColumnTypeName(i)));
                }
            }
            try {
                resultList.add(getResultObjectMap(rs, metaData));
            } catch (Throwable e) {
                log.error("get data error", e);
            }
        });
        listWithQueryColumn.setColumns(queryColumns);
        listWithQueryColumn.setResultList(resultList);
        log.info("query for {} ms, total count:{} sql:{}",
                System.currentTimeMillis() - before,
                listWithQueryColumn.getResultList().size(),
                formatSql(sql));

        return listWithQueryColumn;
    }

    public static ListWithQueryColumn queryForPage(JdbcTemplate jdbcTemplate,
                                                   String sql, int limit, int pageNumber, int pageSize) {
        if (pageNumber < 1 && pageSize < 1) {
             return query(jdbcTemplate,sql,limit);
        }

        if (pageNumber < 1) {
            pageNumber = 1;
        }

        if (pageSize < 1) {
            pageSize = 10;
        }

        int startRow = (pageNumber - 1) * pageSize;

        int totalCount = 0;
        Object countResult = jdbcTemplate.queryForList("select count(1) from ("+ sql+") tmp", Object.class);
        totalCount = Integer.parseInt(String.valueOf(((List) countResult).get(0)));

        sql = sql + " LIMIT " + startRow + ", " + pageSize;
        ListWithQueryColumn result = query(jdbcTemplate,sql,limit);
        result.setPageNumber(pageNumber);
        result.setPageSize(pageSize);
        result.setTotalCount(totalCount);
        return result;
    }

    public static String formatSql(String sql) {
        try {
            return SQLUtils.formatMySql(sql);
        } catch (Exception e) {
            log.warn("format sql error ", e);
        }
        return sql;
    }

    public static Map<String, Object> getResultObjectMap(ResultSet rs, ResultSetMetaData metaData) throws SQLException {
        Map<String, Object> map = new LinkedHashMap<>();

        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            String key = metaData.getColumnLabel(i);
            Object value = rs.getObject(key);
            map.put(key, value instanceof byte[] ? new String((byte[]) value) : value);
        }

        return map;
    }
}
