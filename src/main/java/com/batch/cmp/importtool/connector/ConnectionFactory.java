package com.iqvia.cmp.importtool.connector;

import com.iqvia.cmp.importtool.config.BatchConfigProperties;
import com.iqvia.cmp.importtool.connector.impl.ExternalFileShareConnector;
import com.iqvia.cmp.importtool.connector.impl.SharePointConnector;
import com.iqvia.cmp.importtool.util.MigrationJobUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import static com.iqvia.cmp.importtool.util.Constants.FILE_SHARE;
import static com.iqvia.cmp.importtool.util.Constants.SHARE_POINT;

@Component
public class ConnectionFactory {

	
	Logger log = LoggerFactory.getLogger(getClass());
	
	private final BatchConfigProperties configProperties;
	
	public ConnectionFactory(BatchConfigProperties configProperties) {
		this.configProperties =  configProperties;
	}

    /**
     * @
     *  Register any new connector to be used
     *
     *
     */
	public Connector getInputSourceConnector() {
		String connector = StringUtils.defaultIfBlank(MigrationJobUtil.getJobRequestParameters().getSourceConnectorName(),"");
		log.info("Connecting to Connector {}", connector);
        return switch (connector.toUpperCase()) {
            case FILE_SHARE -> new ExternalFileShareConnector(configProperties);
            case SHARE_POINT -> {
                String url = MigrationJobUtil.getJobRequestParameters().getSourceConnectorName();
                yield new SharePointConnector(url, "", "");
            }
            default -> {
                log.info("NO SOURCE CONNECTOR FOUND");
                throw new IllegalArgumentException("NO SOURCE CONNECTOR FOUND: " + connector);
            }
        };
	}	
	
}
