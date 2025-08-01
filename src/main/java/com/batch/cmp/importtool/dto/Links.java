package com.iqvia.cmp.importtool.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class Links {

  private Data data;

  @Setter
  @Getter
  @ToString
  public static class Data {

    private Self self;

    @Setter
    @Getter
    @ToString
    public static class Self {

      private String body;
      private String content_type;
      private String href;
      private String method;
      private String name;
    }
  }

}
