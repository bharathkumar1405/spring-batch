package com.iqvia.cmp.importtool.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * This class is used to hold the response of the workspace creation request
 */


@Setter
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class OtcsResponse {

  private Links links;
  private Results results;

}
