package com.woodpecker.connector.plugin;

import com.woodpecker.common.ConfigConstants;
import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;
import com.woodpecker.common.datasource.jdbc.JdbcDataSourceManager;
import com.woodpecker.common.exception.WoodpeckerException;
import org.slf4j.Logger;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

public class HiveDataSourceClient extends JdbcDataSourceClient {

    @Override
    public Connection getConnection(BaseJdbcDataSourceInfo baseJdbcDataSourceInfo) throws SQLException {

        if(KerberosUtils.checkKerberosConfig(baseJdbcDataSourceInfo.getKeytabPrincipal(), baseJdbcDataSourceInfo.getKeytabFile(), baseJdbcDataSourceInfo.getKrb5ConfFile())){
            KerberosUtils.initKerberos(baseJdbcDataSourceInfo.getKeytabPrincipal(), baseJdbcDataSourceInfo.getKeytabFile(), baseJdbcDataSourceInfo.getKrb5ConfFile());
        }
        return JdbcDataSourceManager.getInstance().getDataSource(baseJdbcDataSourceInfo).getConnection();
    }


    @Override
    public Connection getConnection(Map<String,Object> configMap, Logger logger) throws WoodpeckerException {
        try {
            if(KerberosUtils.checkKerberosConfig(String.valueOf(configMap.get(ConfigConstants.KEYTAB_PRINCIPAL)), String.valueOf(configMap.get(ConfigConstants.KEYTAB_FILE)), String.valueOf(configMap.get(ConfigConstants.KRB5_CONF)))){
                KerberosUtils.initKerberos(String.valueOf(configMap.get(ConfigConstants.KEYTAB_PRINCIPAL)), String.valueOf(configMap.get(ConfigConstants.KEYTAB_FILE)), String.valueOf(configMap.get(ConfigConstants.KRB5_CONF)));
            }
            DataSource dataSource = getDataSource(configMap);
            if (dataSource != null) {
                Connection connection = dataSource.getConnection();
                logger.info("get connection success : {}",  configMap.get("url") + "[username=" + configMap.get("user") + "]");
                return connection;
            } else {
                logger.error("get datasource error");
                throw new WoodpeckerException("can not get datasource");
            }
        } catch (SQLException exception) {
            logger.error("get connection error :", exception);
            throw new WoodpeckerException(exception);
        }
    }
}
