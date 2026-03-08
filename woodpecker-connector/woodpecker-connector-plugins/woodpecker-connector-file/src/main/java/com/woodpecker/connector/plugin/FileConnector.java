package com.woodpecker.connector.plugin;

import com.woodpecker.connector.api.Connector;

import java.util.Collections;
import java.util.List;

public class FileConnector implements Connector {

    @Override
    public List<String> keyProperties() {
        return Collections.emptyList();
    }
}
