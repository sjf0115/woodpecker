package com.woodpecker.connector.api;

import java.util.List;

public interface StatementSplitter {

    List<String> splitStatements(String body);
}
