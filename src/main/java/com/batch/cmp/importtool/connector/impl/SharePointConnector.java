package com.iqvia.cmp.importtool.connector.impl;

import com.iqvia.cmp.importtool.connector.Connector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SharePointConnector implements Connector{

	private static final long serialVersionUID = 1L;

	private transient Logger log = LoggerFactory.getLogger(getClass());
	
	private final String url;
	private final String username;
	private final String password;
	
	public SharePointConnector() {
		this.url = "";
		this.username = "";
		this.password = "";
		
	}
	public SharePointConnector(String url, String username, String password) {
		this.url = url;
		this.username = username;
		this.password = password;
	}
	
	@Override
	public void connect() {
		// TODO Auto-generated method stub
		
	}
	 

}
