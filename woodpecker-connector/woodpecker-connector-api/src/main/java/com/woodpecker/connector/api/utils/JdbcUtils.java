package com.woodpecker.connector.api.utils;

import com.woodpecker.connector.api.Dialect;
import com.woodpecker.connector.api.TypeConverter;
import com.woodpecker.connector.api.entity.JdbcOptions;
import com.woodpecker.connector.api.entity.StructField;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class JdbcUtils {

    public static boolean tableExists(Connection connection, JdbcOptions options, Dialect dialect) {
        PreparedStatement statement = null;
        try {
            String table = options.getTableName();
            statement = connection.prepareStatement(dialect.getTableExistsQuery(table));
            statement.setQueryTimeout(options.getQueryTimeout());
            statement.execute();
        } catch (SQLException e) {
            log.error("tableExists error : ", e);
            return false;
        } finally {
            if (statement != null) {
                try {
                    statement.close();
                } catch (SQLException e){
                    log.error("close statement error : ", e);
                }
            }
        }

        return true;
    }

    public static String getCreateTableStatement(String table, List<StructField> fields, Dialect dialect, TypeConverter typeConverter) {
        if (CollectionUtils.isNotEmpty(fields)) {
            String columns = fields.stream().map(field ->
                    dialect.quoteIdentifier(field.getName()) + " " + typeConverter.convertToOriginType(field.getDataType())).collect(Collectors.joining(","));

            return String.format("CREATE TABLE IF NOT EXISTS %s (%s)", table, columns);
        }

        return null;
    }

    public static String getInsertStatement(String table, List<StructField> fields, Dialect dialect) {
        if (CollectionUtils.isNotEmpty(fields)) {
            String columns = fields.stream().map(field -> dialect.quoteIdentifier(field.getName())).collect(Collectors.joining(","));

            String placeholders = fields.stream().map(field -> "?").collect(Collectors.joining(","));

            return String.format("INSERT INTO %s (%s) VALUES (%s)", table, columns, placeholders);
        }

        return null;
    }

    public static List<StructField> getSchema(ResultSet resultSet, Dialect dialect, TypeConverter typeConverter) throws SQLException{
        ResultSetMetaData metaData =  resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();

        List<StructField> fields = new ArrayList<>(columnCount);
        for (int i=0; i<columnCount; i++) {
            String columnName = metaData.getColumnName(i+1);
            int type = metaData.getColumnType(i+1);
            String typeName = metaData.getColumnTypeName(i+1);
            int fieldSize = metaData.getPrecision(i + 1);
            int fieldScale = metaData.getScale(i + 1);
            boolean isSigned = false;
            try {
                isSigned = metaData.isSigned(i + 1);
            } catch (SQLException e) {
                log.error("isSigned method : ", e);
            }
            boolean isNullable = metaData.isNullable(i + 1) != ResultSetMetaData.columnNoNulls;

            StructField field = new StructField();
            String[] columns = columnName.split("\\.");
            if (columns.length > 1) {
                columnName = columns[columns.length - 1];
            }
            field.setName(columnName.toLowerCase());
            field.setDataType(typeConverter.convert(typeName));
            field.setNullable(isNullable);
            field.setComment("");

            fields.add(field);
        }

        return fields;
    }

}
