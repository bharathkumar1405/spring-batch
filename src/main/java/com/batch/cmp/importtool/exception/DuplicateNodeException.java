package com.iqvia.cmp.importtool.exception;

import lombok.Getter;

@Getter
public class DuplicateNodeException extends RuntimeException{
    private final int statusCode;

    public DuplicateNodeException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public DuplicateNodeException(String message, Throwable cause, int statusCode) {
        super(message, cause);
        this.statusCode = statusCode;
    }
}
