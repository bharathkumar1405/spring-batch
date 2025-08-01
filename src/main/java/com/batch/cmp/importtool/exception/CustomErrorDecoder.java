package com.iqvia.cmp.importtool.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
public class CustomErrorDecoder implements ErrorDecoder {


  private final ErrorDecoder defaultErrorDecoder = new Default();

  @Override
  public Exception decode(String methodKey, Response response) {

    ExceptionMessage message = null;
    try (InputStream bodyIs = response.body()
        .asInputStream()) {
      ObjectMapper mapper = new ObjectMapper();
      message = mapper.readValue(bodyIs, ExceptionMessage.class);
    } catch (IOException e) {
      log.error("Error while parsing Error Message from Rest call ", e);
    }

    String errorMessage = (
        (message != null && message.getMessage() != null && !message.getMessage().isBlank())
            ? message.getMessage() : "");
    if (errorMessage.isBlank()) {
      errorMessage = (
          (message != null && message.getError() != null && !message.getError().isBlank())
              ? message.getError() : "");
    }

    HttpStatus httpStatus = HttpStatus.resolve(response.status());
    return switch (response.status()) {
      case 404 -> new RestClientResponseException(
          errorMessage.isBlank() ? HttpStatus.NOT_FOUND.getReasonPhrase() : errorMessage,
          httpStatus.value());
      case 400 -> new RestClientResponseException(
          errorMessage.isBlank() ? HttpStatus.BAD_REQUEST.getReasonPhrase() : errorMessage,
          httpStatus.value());
      case 401 -> new RestClientResponseException(
          errorMessage.isBlank() ? HttpStatus.UNAUTHORIZED.getReasonPhrase() : errorMessage,
          httpStatus.value());
      case 415 -> new RestClientResponseException(
          errorMessage.isBlank() ? HttpStatus.UNSUPPORTED_MEDIA_TYPE.getReasonPhrase()
              : errorMessage, httpStatus.value());
      case 500 -> {
        if(!errorMessage.isBlank() && errorMessage.startsWith("An item with the name")
            && errorMessage.endsWith("already exists.")){
          yield new DuplicateNodeException(
                  errorMessage.isBlank() ? HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase()
                          : errorMessage, httpStatus.value());
        }else {
          yield new RestClientResponseException(
                  errorMessage.isBlank() ? HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase()
                          : errorMessage, httpStatus.value());
        }
      }
      default -> defaultErrorDecoder.decode(methodKey, response);
    };
  }
}
