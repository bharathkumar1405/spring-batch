package com.iqvia.cmp.importtool.exception;

public class OtcsServiceException extends RuntimeException{
    public OtcsServiceException(String message) {
        super(message);
    }

    public OtcsServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public OtcsServiceException(Throwable cause) {
        super(cause);
    }
}
