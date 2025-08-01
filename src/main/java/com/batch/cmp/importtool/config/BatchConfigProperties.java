package com.iqvia.cmp.importtool.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;

import static com.iqvia.cmp.importtool.util.Constants.BATCH_CONFIG;
@Component
@ConfigurationProperties(prefix = BATCH_CONFIG)
public record BatchConfigProperties(int partitionSize,
		int chunkSize,
		int retryLimit,
		List<String> ignoredFilenames) implements Serializable {
}

