package com.woodpecker.connector.api;

import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.connector.api.entity.ScriptMetadata;
import com.woodpecker.connector.api.entity.StatementMetadata;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;

public class LineageParser {

    public static ScriptMetadata parseScript(String script, StatementSplitter statementSplitter, StatementParser  statementParser) {
        if (StringUtils.isEmpty(script)) {
            return null;
        }

        ScriptMetadata scriptMetadata = new ScriptMetadata();
        scriptMetadata.setScript(script);
        List<String> statements = statementSplitter.splitStatements(script);

        if (CollectionUtils.isEmpty(statements)) {
            return null;
        }

        for (int i=0; i<statements.size(); i++) {
            StatementMetadata statementMetadata = new StatementMetadata();
            statementMetadata.setStatementIndex(i);
            statementMetadata.setStatementText(statements.get(i));
            statementMetadata.setStatementParseStartTime(LocalDateTime.now());
            statementMetadata.setStatementMetadataFragment(statementParser.parseStatement(statements.get(i)));
            statementMetadata.setStatementParseEndTime(LocalDateTime.now());
            scriptMetadata.addStatementMetadata(statementMetadata);
        }

        return scriptMetadata;
    }

}
