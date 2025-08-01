package com.iqvia.cmp.importtool.exception;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExceptionMessage {

  private String timestamp;
  private int status;
  private String error;
  private String message;
  private String path;
  private int apiError;

}
