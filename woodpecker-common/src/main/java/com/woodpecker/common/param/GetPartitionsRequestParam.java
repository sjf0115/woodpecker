package com.woodpecker.common.param;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 查询表分区请求参数（目前仅 Hive 支持）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GetPartitionsRequestParam extends ConnectorRequestParam {

    private String database;

    private String table;
}
