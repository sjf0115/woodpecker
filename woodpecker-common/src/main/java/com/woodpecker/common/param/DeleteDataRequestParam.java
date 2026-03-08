package com.woodpecker.common.param;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class DeleteDataRequestParam extends ConnectorRequestParam {

    private String errorDataFileName;
}
