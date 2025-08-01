package com.iqvia.cmp.importtool.dto;

import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryData {

  private Data data;

  @Getter
  @Setter
  public static class Data {
    private Map<String, String> categories;
  }

}
