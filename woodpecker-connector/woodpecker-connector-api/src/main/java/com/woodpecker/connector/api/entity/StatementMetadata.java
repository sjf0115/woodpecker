package com.woodpecker.connector.api.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StatementMetadata {

    private int statementIndex;

    private String statementText;

    private StatementMetadataFragment statementMetadataFragment;

    private LocalDateTime statementParseStartTime;

    private LocalDateTime statementParseEndTime;
}
