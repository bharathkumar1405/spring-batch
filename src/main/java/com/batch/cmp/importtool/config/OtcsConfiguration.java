package com.iqvia.cmp.importtool.config;


import com.iqvia.cmp.importtool.exception.CustomErrorDecoder;
import com.iqvia.cmp.importtool.helper.AuthenticationHelper;
import com.iqvia.cmp.importtool.request.AuthenticationRequest;
import com.iqvia.cmp.importtool.response.AuthenticationResponse;
import com.iqvia.cmp.importtool.util.MigrationJobUtil;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.iqvia.cmp.importtool.util.Constants.DESTINATION_CONNECTOR_SK;
import static com.iqvia.cmp.importtool.util.Constants.HEADERS_HEADER_NAME;

public class OtcsConfiguration {

    public static Logger log = LoggerFactory.getLogger(OtcsConfiguration.class);

    Environment env;


    AuthenticationHelper authenticationHelper;

    private Map<String, AuthenticationResponse> destinationConnectorAuthResponse = new ConcurrentHashMap<>();



    public OtcsConfiguration(Environment env, AuthenticationHelper authenticationHelper) {
        this.env = env;
        this.authenticationHelper = authenticationHelper;
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }

    @Bean
    public RequestInterceptor apiTokenRequestInterceptor() {
        return template ->
        {
            String destinationConnector = getDestinationConnector();
            AuthenticationRequest authenticationRequest = authenticationHelper
                    .getAuthenticationRequest(destinationConnector);

            template.target(authenticationRequest.url());
            if (template.url().contains("/auth")) {
                return;
            }
            AuthenticationResponse authenticationResponse = authenticationHelper
                    .getAuthenticationResponse(authenticationRequest, destinationConnector);
            String header = env.getProperty(HEADERS_HEADER_NAME +destinationConnector);
            if(authenticationResponse != null && StringUtils.isNotBlank(authenticationResponse.ticket())
                    && StringUtils.isNotBlank(header)) {
                template.header(header, authenticationResponse.ticket());
            } else{
                log.error("Token response = {} (OR) Header = {} is Empty ",authenticationResponse,header);
            }
        };
    }

    private static String getDestinationConnector() {
       if (RequestContextHolder.getRequestAttributes() ==null) {
            return MigrationJobUtil.getJobRequestParameters().getDestConnectorName();
        } else {
           ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
           HttpServletRequest request = (servletRequestAttributes != null)? servletRequestAttributes.getRequest():null;
           return (request != null)? request.getParameter(DESTINATION_CONNECTOR_SK):"";
       }
    }


}
