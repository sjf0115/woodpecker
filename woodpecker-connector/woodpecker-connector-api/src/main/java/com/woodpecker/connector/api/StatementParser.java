package com.woodpecker.connector.api;

import com.woodpecker.connector.api.entity.StatementMetadataFragment;

public interface StatementParser {

    StatementMetadataFragment parseStatement(String statement);
}
