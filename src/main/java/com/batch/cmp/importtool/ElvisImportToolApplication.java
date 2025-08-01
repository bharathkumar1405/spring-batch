package com.iqvia.cmp.importtool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableFeignClients
@EnableRetry
@ConfigurationPropertiesScan
public class ElvisImportToolApplication {

	public static void main(String[] args) {
		SpringApplication.run(ElvisImportToolApplication.class, args);
	}

}