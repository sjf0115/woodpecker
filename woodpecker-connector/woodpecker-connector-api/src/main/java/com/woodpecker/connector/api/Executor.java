package com.woodpecker.connector.api;

import com.woodpecker.common.param.*;
import com.woodpecker.common.param.ExecuteRequestParam;

import java.sql.SQLException;

public interface Executor {

    default ConnectorResponse queryForPage(ExecuteRequestParam param) throws Exception {
        return null;
    }

    default ConnectorResponse queryForList(ExecuteRequestParam param) throws Exception {
        return null;
    }

    default ConnectorResponse queryForOne(ExecuteRequestParam param) throws Exception {
        return null;
    }

    /**
     * execute script
     * @param param param
     * @return Map<String,Object>
     */
    default ConnectorResponse deleteData(ExecuteRequestParam param) throws Exception {
        return null;
    }
}
