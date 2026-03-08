package com.woodpecker.connector.plugin;

import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.connector.api.StatementSplitter;

import java.util.Arrays;
import java.util.List;

public class DefaultStatementSplitter implements StatementSplitter {

    @Override
    public List<String> splitStatements(String body) {
        return StringUtils.isEmpty(body) ? null : Arrays.asList(body.split(";"));
    }
}
