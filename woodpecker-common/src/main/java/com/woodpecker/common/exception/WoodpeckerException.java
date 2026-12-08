package com.woodpecker.common.exception;

public class WoodpeckerException extends RuntimeException {

    public WoodpeckerException() {
        super();
    }

    public WoodpeckerException(String message) {
        super(message);
    }

    public WoodpeckerException(String message, Throwable cause) {
        super(message, cause);
    }

    public WoodpeckerException(Throwable cause) {
        super(cause);
    }

    protected WoodpeckerException(String message, Throwable cause,
                                boolean enableSuppression,
                                boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
