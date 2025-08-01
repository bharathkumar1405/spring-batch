package com.iqvia.cmp.importtool.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.IOException;

@Setter
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class Results {

  @JsonDeserialize(using = DataDeserializer.class)
  private Data data;
  private boolean direct_open;
  private long id;
  private int sub_folder_id;

  public static class DataDeserializer extends JsonDeserializer<Data> {

    @Override
    public Data deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
      JsonNode node = jp.getCodec().readTree(jp);
      if (!node.isArray()) {
        ObjectMapper mapper = (ObjectMapper) jp.getCodec();
        return mapper.treeToValue(node, Data.class);
      }
      return null;
    }
  }
}
