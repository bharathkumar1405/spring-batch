package com.iqvia.cmp.importtool.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.MissingResourceException;

@ControllerAdvice
public class GlobalExceptionAdvice {

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Object> restClientResponseException(RestClientResponseException e){
        Map<String,Object> response = new HashMap<>();
        response.put("error", e.getMessage());
        response.put("stacktrace", e.getStackTrace().toString());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @ExceptionHandler(MissingResourceException.class)
    public ResponseEntity<Object> missingResourceException(MissingResourceException e){
        Map<String,Object> response = new HashMap<>();
        response.put("error", e.getMessage());
        response.put("stacktrace", e.getStackTrace()).toString();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleException(Exception e){
        Map<String,Object> response = new HashMap<>();
        response.put("error", e.getMessage());
        response.put("stacktrace", e.getStackTrace().toString());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
