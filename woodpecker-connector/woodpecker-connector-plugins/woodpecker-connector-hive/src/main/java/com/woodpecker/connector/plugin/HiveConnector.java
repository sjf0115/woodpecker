package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;
import com.woodpecker.common.param.ConnectorResponse;
import com.woodpecker.common.param.TestConnectionRequestParam;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.connector.api.DataSourceClient;

import java.sql.*;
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
