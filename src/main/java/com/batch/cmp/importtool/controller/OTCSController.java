package com.iqvia.cmp.importtool.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.iqvia.cmp.importtool.dto.OtcsFormsResponse;
import com.iqvia.cmp.importtool.exception.RestClientResponseException;
import com.iqvia.cmp.importtool.service.ElvisClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static com.iqvia.cmp.importtool.config.ElvisImportBatchConfig.objectMapper;
import static org.apache.commons.lang3.StringUtils.isNumeric;

/** send  @RequestParam("destination_connector") to fetch the token
 *
 */
@RestController
public class OTCSController {

    private static final Logger log = LoggerFactory.getLogger(OTCSController.class);

    ElvisClient elvisClient;

    public OTCSController(ElvisClient elvisClient) {
        this.elvisClient = elvisClient;
    }

    @GetMapping("/api/otcs/getCategories/{id}")
    public String getCategories(@PathVariable String id) throws JsonProcessingException {
        Map<String,Object> response = elvisClient.listCategoriesOnNode(id);
        return objectMapper().writeValueAsString(response);
    }

    @PostMapping("/api/otcs/applyCategory/{id}")
    public String applyCategory(@PathVariable String id, @RequestBody Map<String,Object> map) throws JsonProcessingException {
        Map<String,Object> response = elvisClient.applyCategoryToNode(id,map);
        return objectMapper().writeValueAsString(response);
    }

    @GetMapping("/api/otcs/getCategories")
    public ResponseEntity<Object> getCategoryNames(@RequestParam Map<String,String> request) {
        log.info("getCategoryNames for Request {}", request);
        OtcsFormsResponse otcsFormsResponse = elvisClient.getCategoryNames(request);
        Map<String, String> response =  otcsFormsResponse.getForms().stream().flatMap(forms ->
            forms.getOptions().getFields().entrySet().stream()
        ).filter(entry -> isNumeric(entry.getKey().split("_")[0]))
                .collect(Collectors.toMap(Map.Entry::getKey,
                entry ->entry.getValue().getLabel(),
                (oldValue,newValue)->oldValue,
                LinkedHashMap::new));
        log.info("Response getCategoryNames {}",response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Object> handleRestClientResponseException(RestClientResponseException e) {
        Map<String,Object> response = new HashMap<>();
        response.put("status", e.getStatusCode());
        response.put("error", e.getMessage());
        response.put("stacktrace", e.getStackTrace());
        return new ResponseEntity<>(response,  HttpStatus.OK);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleException(Exception e) {
        Map<String,Object> response = new HashMap<>();
        response.put("error", e.getMessage());
        response.put("stacktrace", e.getStackTrace());
        return new ResponseEntity<>(response,  HttpStatus.OK);
    }
}
