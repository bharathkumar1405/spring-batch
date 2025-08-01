package com.iqvia.cmp.importtool.service;

import com.iqvia.cmp.importtool.config.OtcsConfiguration;
import com.iqvia.cmp.importtool.dto.*;
import com.iqvia.cmp.importtool.exception.RestClientResponseException;
import feign.FeignException;
import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static com.iqvia.cmp.importtool.util.Constants.API_AUTH;


@FeignClient(name = "elvisClient" , url = "default", configuration = OtcsConfiguration.class)
@Retryable(retryFor = {FeignException.class,
        RestClientResponseException.class}, backoff = @Backoff(delay = 1000), listeners = {
        "retryListener"})
public interface ElvisClient {

    @PostMapping(value = API_AUTH, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    Response getOTCSTicket(@RequestBody Map<String,?> map) ;

    @PostMapping(value ="/api/v2/nodes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    OtcsResponse createFile(@RequestBody OtcsRequest requestBody);

    @PostMapping(value ="/api/v2/nodes", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    OtcsResponse createDirectory(@RequestBody OtcsRequest requestBody);

    @GetMapping(value ="/api/v2/nodes/{id}/nodes")
    OtcsDirResponse getAllNodes(@PathVariable String id, @RequestParam Map<String, ?> requestBody);

    @GetMapping("/api/v2/nodes/{id}/categories")
    Map<String,Object> listCategoriesOnNode(@PathVariable String id);

    @PostMapping("/api/v2/nodes/{id}/categories")
    Map<String,Object> applyCategoryToNode(@PathVariable String id, @RequestBody Map<String,?> category);

    @GetMapping("/api/v1/forms/nodes/categories/create")
    OtcsFormsResponse getCategoryNames(@RequestParam Map<String,?> params);

    @PostMapping(value = "/api/v2/nodes/{id}/versions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    OtcsResponse addVersionOfNode(@PathVariable String id,@RequestBody OtcsRequest requestBody);

    @GetMapping("/api/v1/nodes/{id}/versions/latest")
    Map<String,Object> getLatestVersion(@PathVariable String id);


}
