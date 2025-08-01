package com.iqvia.cmp.importtool.mapper;


import com.iqvia.cmp.importtool.helper.DAOHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class GenericRowMapper implements RowMapper<JSONObject> {
	
	/**
	 *  Common Logging
	 */
	private static final Logger LOG = LogManager.getLogger(GenericRowMapper.class);
	
	/**
	 * Mapping resultset data to JSON object
	 * @param rs
	 * @param rowNum
	
	 * @return JSONObject 
	 * @throws SQLException
	 * @see org.springframework.jdbc.core.RowMapper#mapRow(ResultSet, int)
	 */
	@Override
	public JSONObject mapRow(ResultSet rs, int rowNum) throws SQLException 
	{
		
		int columnCount = rs.getMetaData().getColumnCount(); 
		JSONObject joOutputData = new JSONObject(); 
		
		 for(int i=1;i<=columnCount;i++){
			 try {
				 if(rs.getString(i)!=null){
					 joOutputData.put(rs.getMetaData().getColumnName(i),rs.getString(i));
				 }else{
					 joOutputData.put(rs.getMetaData().getColumnName(i),""); 
				 } 
			} catch (JSONException e) {
				
				LOG.error("Error: {}", DAOHelper.fetchPrintStackTrace(e));
			}
		 } 
		 
		return joOutputData;
	}
	
}

