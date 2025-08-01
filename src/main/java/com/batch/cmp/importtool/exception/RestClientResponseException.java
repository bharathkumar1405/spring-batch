package com.iqvia.cmp.importtool.exception;

import lombok.Getter;

@Getter
public class RestClientResponseException extends RuntimeException {

  private final int statusCode;

  public RestClientResponseException(String message, int statusCode) {
    super(message);
    this.statusCode = statusCode;
  }

}
