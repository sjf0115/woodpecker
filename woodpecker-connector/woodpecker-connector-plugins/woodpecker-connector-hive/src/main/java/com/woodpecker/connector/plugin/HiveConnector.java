package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;
import com.woodpecker.common.datasource.jdbc.utils.JdbcDataSourceUtils;
import com.woodpecker.common.param.ConnectorRequestParam;
import com.woodpecker.common.param.ConnectorResponse;
import com.woodpecker.common.param.GetPartitionsRequestParam;
import com.woodpecker.common.param.TestConnectionRequestParam;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.connector.api.DataSourceClient;
import org.apache.commons.collections4.MapUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HiveConnector extends JdbcConnector {

    public HiveConnector(DataSourceClient dataSourceClient) {
        super(dataSourceClient);
    }

    @Override
    public BaseJdbcDataSourceInfo getDatasourceInfo(Map<String,String> param) {
        return new HiveDataSourceInfo(param);
    }

    @Override
    public ResultSet getMetadataColumns(DatabaseMetaData metaData, String catalog, String schema, String tableName, String columnName) throws SQLException {
        return metaData.getColumns(null, catalog, tableName, columnName);
    }

    @Override
    protected ResultSet getMetadataTables(DatabaseMetaData metaData, String catalog, String schema) throws SQLException {
        return metaData.getTables(null, catalog, null, TABLE_TYPES);
    }

    @Override
    protected ResultSet getPrimaryKeys(DatabaseMetaData metaData, String catalog, String schema, String tableName) throws SQLException {
        return null;
    }

    /**
     * 查询 Hive 表分区，返回形如 date=20201016/hour=10 的分区表达式列表
     */
    @Override
    public ConnectorResponse getPartitions(ConnectorRequestParam param) {
        if (!(param instanceof GetPartitionsRequestParam)) {
            return ConnectorResponse.builder()
                    .status(ConnectorResponse.Status.ERROR)
                    .errorMsg("get partitions param must be GetPartitionsRequestParam")
                    .build();
        }

        GetPartitionsRequestParam partitionsParam = (GetPartitionsRequestParam) param;
        Map<String, String> paramMap = JSONUtils.toMap(param.getDataSourceParam());
        if (MapUtils.isEmpty(paramMap)) {
            return ConnectorResponse.builder()
                    .status(ConnectorResponse.Status.ERROR)
                    .errorMsg("hive datasource param is no validate")
                    .build();
        }

        Connection connection = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            connection = getConnection(param.getDataSourceParam(), paramMap);
            stmt = connection.createStatement();
            rs = stmt.executeQuery("SHOW PARTITIONS " + partitionsParam.getDatabase() + "." + partitionsParam.getTable());
            List<String> partitions = new ArrayList<>();
            while (rs.next()) {
                partitions.add(rs.getString(1));
            }
            return ConnectorResponse.builder()
                    .status(ConnectorResponse.Status.SUCCESS)
                    .result(partitions)
                    .build();
        } catch (Exception e) {
            logger.error("get partitions error, param is {} : ", JSONUtils.toJsonString(param), e);
            return ConnectorResponse.builder()
                    .status(ConnectorResponse.Status.ERROR)
                    .errorMsg(e.getMessage())
                    .build();
        } finally {
            JdbcDataSourceUtils.closeResult(rs);
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    logger.error("close statement error", e);
                }
            }
            JdbcDataSourceUtils.releaseConnection(connection);
        }
    }

    @Override
    public ConnectorResponse testConnect(TestConnectionRequestParam param) {
        Map<String,String> paramMap = JSONUtils.toMap(param.getDataSourceParam());
        BaseJdbcDataSourceInfo dataSourceInfo = getDatasourceInfo(paramMap);
        if(KerberosUtils.checkKerberosConfig(dataSourceInfo.getKeytabPrincipal(), dataSourceInfo.getKeytabFile(), dataSourceInfo.getKrb5ConfFile())){
            KerberosUtils.initKerberos(dataSourceInfo.getKeytabPrincipal(), dataSourceInfo.getKeytabFile(), dataSourceInfo.getKrb5ConfFile());
        }
        dataSourceInfo.loadClass();
        try (Connection con = DriverManager.getConnection(dataSourceInfo.getJdbcUrl(), dataSourceInfo.getUser(), dataSourceInfo.getPassword())) {
            boolean result = con != null;
            if (result) {
                con.close();
            }
            return ConnectorResponse.builder().status(ConnectorResponse.Status.SUCCESS).result(result).build();
        } catch (SQLException e) {
            logger.error("test connect error, param is {} :", JSONUtils.toJsonString(param), e);
            return ConnectorResponse.builder()
                    .status(ConnectorResponse.Status.ERROR)
                    .result(false)
                    .errorMsg(e.getMessage())
                    .build();
        }
    }

}
