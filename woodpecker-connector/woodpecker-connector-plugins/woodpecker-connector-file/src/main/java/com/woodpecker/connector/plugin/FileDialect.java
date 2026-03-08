package com.woodpecker.connector.plugin;

import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.connector.api.Dialect;
import com.woodpecker.connector.api.entity.ResultList;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

public class FileDialect implements Dialect {

    @Override
    public String getDriver() {
        return null;
    }

    @Override
    public String getColumnPrefix() {
        return null;
    }

    @Override
    public String getColumnSuffix() {
        return null;
    }

    @Override
    public List<String> getExcludeDatabases() {
        return null;
    }

    @Override
    public String getErrorDataScript(Map<String, String> configMap) {
        String errorDataFileName = configMap.get("error_data_file_name");
        if (StringUtils.isNotEmpty(errorDataFileName)) {
            return errorDataFileName + ".csv";
        }
        return null;
    }

    @Override
    public String getValidateResultDataScript(Map<String, String> configMap) {
        String executionId = configMap.get("execution_id");
        if (StringUtils.isNotEmpty(executionId)) {
            return executionId + "/validate_result.csv";
        }
        return null;
    }

    @Override
    public ResultList getPageFromResultSet(Statement sourceConnectionStatement, ResultSet rs, String sourceTable, int start, int end) throws SQLException {
        return null;
    }
}
