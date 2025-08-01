package com.iqvia.cmp.importtool.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Data {

  private Properties properties;

  @JsonDeserialize(using = VersionDeserializer.class)
  private Versions versions;


  public static class VersionDeserializer extends JsonDeserializer<Versions> {

    @Override
    public Versions deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
      JsonNode node = jp.getCodec().readTree(jp);
      if (!node.isArray()) {
        ObjectMapper mapper = (ObjectMapper) jp.getCodec();
        return mapper.treeToValue(node, Versions.class);
      }
      return null;
    }
  }

  @Setter
  @Getter
  @ToString
  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class Properties {

    private String deleted;
    private Long id;
    private String initials;
    @JsonProperty("leader_id")
    private Long leaderId;
    private String name;
    @JsonProperty("name_formatted")
    private String nameFormatted;
    private Long type;
    @JsonProperty("type_name")
    private String typeName;

  }

  @Setter
  @Getter
  @ToString
  @JsonIgnoreProperties(ignoreUnknown = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class Versions {

    private String description;
    @JsonProperty("file_name")
    private String fileName;
    private String id;
    @JsonProperty("version_id")
    private String versionId;
    @JsonProperty("version_number")
    private String versionNumber;
    @JsonProperty("version_number_major")
    private String versionNumberMajor;
    @JsonProperty("version_number_minor")
    private String versionNumberMinor;
    @JsonProperty("version_number_name")
    private String versionNumberName;

  }
}
