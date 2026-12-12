package com.woodpecker.common.datasource.jdbc.utils;

import com.alibaba.druid.sql.SQLUtils;
import com.woodpecker.common.entity.ListWithQueryColumn;
import com.woodpecker.common.entity.QueryColumn;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.StatementCallback;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.jdbc.support.rowset.SqlRowSetMetaData;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class SqlUtils {

    private static final int DEFAULT_LIMIT = 1000;

    /**
     * 每线程「当前 Statement 持有器」：对比执行引擎在提交查询前放入本次执行的
     * {@link AtomicReference}，{@link #query} 命中时把真实 JDBC Statement 发布进去，
     * 供 kill 线程调用 {@link Statement#cancel()} 主动中断（JDBC 阻塞读不响应 interrupt）。
     * 未设置持有器时（探查等其它调用方）走原 queryForRowSet 路径，行为完全不变。
     */
    private static final ThreadLocal<AtomicReference<Statement>> STATEMENT_HOLDER = new ThreadLocal<>();

    public static void publishStatementHolder(AtomicReference<Statement> holder) {
        STATEMENT_HOLDER.set(holder);
    }

    public static void clearStatementHolder() {
        STATEMENT_HOLDER.remove();
    }

    public static ListWithQueryColumn query(JdbcTemplate jdbcTemplate, String sql, int limit) {
        AtomicReference<Statement> holder = STATEMENT_HOLDER.get();
        if (holder != null) {
            return queryWithStatementCapture(jdbcTemplate, sql, limit, holder);
        }
        long before = System.currentTimeMillis();
        ListWithQueryColumn listWithQueryColumn = new ListWithQueryColumn();
        if (limit <= 0) {
            jdbcTemplate.setMaxRows(DEFAULT_LIMIT);
        } else {
            jdbcTemplate.setMaxRows(Math.min(limit, DEFAULT_LIMIT));
        }

        SqlRowSet rowSet = jdbcTemplate.queryForRowSet(sql);
        SqlRowSetMetaData metaData = rowSet.getMetaData();
        List<QueryColumn> queryColumns = new ArrayList<>();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            queryColumns.add(new QueryColumn(metaData.getColumnLabel(i), metaData.getColumnTypeName(i)));
        }
        listWithQueryColumn.setColumns(queryColumns);

        List<Map<String, Object>> resultList = new ArrayList<>();

        try {
            while (rowSet.next()) {
                resultList.add(getResultObjectMap(rowSet, metaData));
            }
        } catch (Throwable e) {
            log.error("get data error", e);
        }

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

    /**
     * 可中断查询：通过 {@link StatementCallback} 拿到真实 Statement 并发布到持有器，
     * kill 线程可对其调用 {@link Statement#cancel()} 中断阻塞中的 executeQuery；
     * 结果与 queryForRowSet 路径一致（全量物化为 ListWithQueryColumn）。
     */
    private static ListWithQueryColumn queryWithStatementCapture(JdbcTemplate jdbcTemplate, String sql,
                                                                 int limit, AtomicReference<Statement> holder) {
        long before = System.currentTimeMillis();
        int maxRows = limit <= 0 ? DEFAULT_LIMIT : Math.min(limit, DEFAULT_LIMIT);
        ListWithQueryColumn result = jdbcTemplate.execute((StatementCallback<ListWithQueryColumn>) stmt -> {
            holder.set(stmt);
            try {
                stmt.setMaxRows(maxRows);
                ResultSet rs = stmt.executeQuery(sql);
                ResultSetMetaData metaData = rs.getMetaData();
                List<QueryColumn> queryColumns = new ArrayList<>();
                for (int i = 1; i <= metaData.getColumnCount(); i++) {
                    queryColumns.add(new QueryColumn(metaData.getColumnLabel(i), metaData.getColumnTypeName(i)));
                }
                List<Map<String, Object>> resultList = new ArrayList<>();
                while (rs.next()) {
                    resultList.add(getResultObjectMap(rs, metaData));
                }
                ListWithQueryColumn column = new ListWithQueryColumn();
                column.setColumns(queryColumns);
                column.setResultList(resultList);
                return column;
            } finally {
                holder.compareAndSet(stmt, null);
            }
        });

        log.info("query for {} ms, total count:{} sql:{}",
                System.currentTimeMillis() - before,
                result == null ? 0 : result.getResultList().size(),
                formatSql(sql));
        return result;
    }

    private static Map<String, Object> getResultObjectMap(ResultSet rs, ResultSetMetaData metaData) throws SQLException {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            String key = metaData.getColumnLabel(i);
            Object value = rs.getObject(i);
            map.put(key, value instanceof byte[] ? new String((byte[]) value) : value);
        }
        return map;
    }

    private static Map<String, Object> getResultObjectMap(SqlRowSet rs, SqlRowSetMetaData metaData) throws SQLException {
        Map<String, Object> map = new LinkedHashMap<>();

        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            String key = metaData.getColumnLabel(i);
            Object value = rs.getObject(key);
            map.put(key, value instanceof byte[] ? new String((byte[]) value) : value);
        }

        return map;
    }
}
