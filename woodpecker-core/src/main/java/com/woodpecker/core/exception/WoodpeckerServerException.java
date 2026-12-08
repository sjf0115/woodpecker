package com.woodpecker.core.exception;

import com.woodpecker.common.exception.WoodpeckerException;
import com.woodpecker.core.enums.Status;
import org.apache.commons.collections4.CollectionUtils;

import java.text.MessageFormat;
import java.util.Arrays;

/**
 * 服务端业务异常，继承 common.WoodpeckerException，携带 Status 错误码，支持 MessageFormat 参数化。
 */
public class WoodpeckerServerException extends WoodpeckerException {

    private Status status;

    public WoodpeckerServerException(String message) {
        super(message);
    }

    public WoodpeckerServerException(String message, Throwable cause) {
        super(message, cause);
    }

    public WoodpeckerServerException(Throwable cause) {
        super(cause);
    }

    public WoodpeckerServerException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public WoodpeckerServerException(Status status) {
        super(status.getMsg());
        this.status = status;
    }

    public WoodpeckerServerException(Status status, Throwable cause) {
        super(status.getMsg(), cause);
        this.status = status;
    }

    public WoodpeckerServerException(Status status, Object... statusParams) {
        super(CollectionUtils.isEmpty(Arrays.asList(statusParams)) ? status.getMsg() : MessageFormat.format(status.getMsg(), statusParams));
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }
}
