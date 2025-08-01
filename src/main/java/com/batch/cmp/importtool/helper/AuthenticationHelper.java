package com.iqvia.cmp.importtool.helper;

import com.iqvia.cmp.importtool.dao.MigrationDAO;
import com.iqvia.cmp.importtool.request.AuthenticationRequest;
import com.iqvia.cmp.importtool.response.AuthenticationResponse;
import com.iqvia.cmp.importtool.response.JobAuthenticationResponse;
import com.iqvia.cmp.importtool.service.ElvisClient;
import com.iqvia.cmp.importtool.vo.MigrationJobAuthenticationVO;
import feign.Response;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jasypt.encryption.StringEncryptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.iqvia.cmp.importtool.config.ElvisImportBatchConfig.objectMapper;
import static com.iqvia.cmp.importtool.util.Constants.*;
import static com.iqvia.cmp.importtool.util.DateTimeUtil.getTokenExpiryDuration;

@Service
public class AuthenticationHelper {

    public static final Logger log = LoggerFactory.getLogger(AuthenticationHelper.class);

    private static final Object lock = new Object();
    MigrationDAO migrationDAO;

    ApplicationContext context;

    private final Map<String, AuthenticationRequest> destinationConnectorAuthRequest = new ConcurrentHashMap<>();

    private final Map<String, AuthenticationResponse> destinationConnectorAuthResponse = new ConcurrentHashMap<>();


    public AuthenticationHelper(ApplicationContext context, MigrationDAO migrationDAO) {
        this.context = context;
        this.migrationDAO = migrationDAO;
    }

    public AuthenticationRequest getAuthenticationRequest(String destination){
        if(!destinationConnectorAuthRequest.containsKey(destination)){
            JobAuthenticationResponse auth = migrationDAO.fetchMigrationJobAuthentication(1,1);
            MigrationJobAuthenticationVO authenticationVO = auth.getMigrationJobAuthentication();
            destinationConnectorAuthRequest.put(authenticationVO.getDestinationConnectorName(),
                    AuthenticationRequest.builder()
                            .connectorName(authenticationVO.getDestinationConnectorName())
                            .url(authenticationVO.getDestinationBasePath())
                            .username(authenticationVO.getDestinationUserName())
                            .password(authenticationVO.getDestinationPassword()).build());
        }
        return destinationConnectorAuthRequest.get(destination);
    }

    public AuthenticationResponse getAuthenticationResponse(AuthenticationRequest req, String destinationConnector)  {
        AuthenticationResponse authenticationResponse = destinationConnectorAuthResponse.get(destinationConnector);
        if (isTokenInvalid(authenticationResponse)) {
            synchronized (lock) {
                authenticationResponse = destinationConnectorAuthResponse.get(destinationConnector);
                if (isTokenInvalid(authenticationResponse)) {
                    try {
                        log.info("Invalid Token {}",authenticationResponse);
                        log.debug("Thread entering fetch Token {}",Thread.currentThread().getName());
                        ElvisClient elvisTokenService = context.getBean(ElvisClient.class);
                        Map<String, String> map = new HashMap<>();
                        map.put(USER_NAME, req.username());
                        map.put(PASSWORD, req.password());
                        Response response = elvisTokenService.getOTCSTicket(map);

                        AuthenticationResponse authResponse = getAuthenticationResponse(response);
                        destinationConnectorAuthResponse.put(destinationConnector, authResponse);
                        log.debug("Thread Leaving fetch Token {}",Thread.currentThread().getName());
                        return authResponse;
                    }catch (IOException e){
                        log.error("Error parsing JSON {}",e.getMessage());
                    }
                }
            }
        }
        return authenticationResponse;
    }

    private boolean isTokenInvalid(AuthenticationResponse authenticationResponse) {
        return authenticationResponse == null ||
                StringUtils.isBlank(authenticationResponse.ticket()) ||
                authenticationResponse.expiryTime() <= System.currentTimeMillis();
    }

    private AuthenticationResponse getAuthenticationResponse(Response response) throws IOException {
        String json = IOUtils.toString(response.body().asInputStream(), StandardCharsets.UTF_8);
        if(response.status() !=200){
            log.error("Authentication Error {}",json);
        }
        Map responseBody = objectMapper().readValue(json, Map.class);
        String date = response.headers().get(DATE).toArray()[0].toString();
        String otcsTicketExpires = response.headers().get(OTCS_TICKET_EXPIRES).toArray()[0].toString();
        Duration tokenExpiryDuration = getTokenExpiryDuration(date,otcsTicketExpires);
        log.info("Date Time {} Fetched ticket {}", LocalDateTime.now(),responseBody.get(TICKET));
        return new AuthenticationResponse((String) responseBody.get(TICKET),
                System.currentTimeMillis() + tokenExpiryDuration.toMillis());
    }

}
