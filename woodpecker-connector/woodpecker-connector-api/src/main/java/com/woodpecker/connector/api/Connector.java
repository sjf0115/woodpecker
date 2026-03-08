package com.woodpecker.connector.api;

import com.woodpecker.common.param.*;

import java.sql.SQLException;
import java.util.List;

public interface Connector {

    /**
     * get databases
     * @param param GetDatabasesRequestParam
     * @return
     */
    default ConnectorResponse getDatabases(GetDatabasesRequestParam param) throws SQLException {
        return null;
    }

    /**
     * get tables
     * @param param GetTablesRequestParam
     * @return
     */
    default ConnectorResponse getTables(GetTablesRequestParam param) throws SQLException {
        return null;
    }

    /**
     * get columns
     * @param param GetColumnsRequestParam
     * @return
     */
    default ConnectorResponse getColumns(GetColumnsRequestParam param) throws SQLException {
        return null;
    }

    /**
     * get partitions
     * @param param ConnectorRequestParam
     * @return
     */
    default ConnectorResponse getPartitions(ConnectorRequestParam param) {
        return null;
    }

    /**
     * test connect
     * @param param TestConnectionRequestParam
     * @return
     */
    default ConnectorResponse testConnect(TestConnectionRequestParam param) {
        return null;
    }

    List<String> keyProperties();
}
