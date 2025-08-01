package com.iqvia.cmp.importtool.config;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.iqvia.cmp.importtool.util.Constants.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ConfigurationProperties(prefix = CSV_HEADER_CONFIG)
public class CSVHeaderMappingConfig {

    private static Map<String,String> csvHeaderMappings = new HashMap<>();

    private List<String> sourcePath;
    private List<String> filename;
    private List<String> documentTitle;
    private List<String> version;


    @PostConstruct
    public void init() {
        csvHeaderMappings.putAll(getMap(sourcePath,SOURCE_FILE_PATH_POJO));
        csvHeaderMappings.putAll(getMap(filename,FILENAME_POJO));
        csvHeaderMappings.putAll(getMap(documentTitle,DOCUMENT_TITLE_POJO));
        csvHeaderMappings.putAll(getMap(version,VERSION_POJO));
    }

    private Map<String, String> getMap(List<String> headerList, String pojoVariable) {
        return headerList.stream()
                .flatMap(list -> Stream.of(list, list.toUpperCase(),
                        list.toLowerCase(), StringUtils.capitalize(list),StringUtils.uncapitalize(list)))
                .collect(Collectors.toMap(key -> key, obj -> pojoVariable, (s, s2) -> s));
    }

    public static Map<String,String> getCsvHeaderMapping(){
        return Collections.unmodifiableMap(csvHeaderMappings);
    }

}
