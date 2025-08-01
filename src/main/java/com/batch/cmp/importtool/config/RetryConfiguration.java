package com.iqvia.cmp.importtool.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.retry.annotation.EnableRetry;

@Configuration
@Slf4j
@EnableRetry
public class RetryConfiguration {

  @Bean
  public RetryListener retryListener() {
    return new RetryListener() {

      @Override
      public <T, E extends Throwable> void onError(RetryContext context,
          RetryCallback<T, E> callback, Throwable throwable) {
        log.info(
            "Encountered error during retry operation, Retry Count : {} Message : {} ",
            context.getRetryCount(), throwable.getMessage());
      }
    };
  }

}
