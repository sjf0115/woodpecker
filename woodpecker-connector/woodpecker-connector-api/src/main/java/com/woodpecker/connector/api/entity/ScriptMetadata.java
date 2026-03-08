package com.woodpecker.connector.api.entity;

import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import java.util.ArrayList;
import java.util.List;

@Data
public class ScriptMetadata {

    private String script;

    private List<StatementMetadata> statementMetadataList;

    public void addStatementMetadata(StatementMetadata statementMetadata) {
        if (CollectionUtils.isEmpty(statementMetadataList)) {
            statementMetadataList = new ArrayList<>();
        }
        statementMetadataList.add(statementMetadata);
    }
}
