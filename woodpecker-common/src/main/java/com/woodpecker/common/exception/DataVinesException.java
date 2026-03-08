package com.woodpecker.common.exception;

public class DataVinesException extends RuntimeException {

    public DataVinesException() {
        super();
    }

    public DataVinesException(String message) {
        super(message);
    }

    public DataVinesException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataVinesException(Throwable cause) {
        super(cause);
    }

    protected DataVinesException(String message, Throwable cause,
                                boolean enableSuppression,
                                boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

}
