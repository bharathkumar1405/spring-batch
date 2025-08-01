package com.iqvia.cmp.importtool.mapper;

import com.iqvia.cmp.importtool.dao.manager.ParameterizedRowMapper;
import org.springframework.beans.*;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.support.JdbcUtils;

import java.beans.PropertyDescriptor;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;

public class GenericParameterizedBeanPropertyRowMapper<T> 
extends BeanPropertyRowMapper<T> implements 
ParameterizedRowMapper<T> 
{

	/**
	 * Method newInstance.
	 * @param mappedClass
	
	
	 * @return  <T>   */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static <T> GenericParameterizedBeanPropertyRowMapper<T> newInstance(Class<T> mappedClass) 
	{
		GenericParameterizedBeanPropertyRowMapper newInstance = 
		new GenericParameterizedBeanPropertyRowMapper(); 
		newInstance.setMappedClass(mappedClass);
		return newInstance;
	}
	
	/**
	 * Field mappedClass.
	 */
	private Class<T> mappedClass;
	/**
	 * Field checkFullyPopulated.
	 */
	private boolean checkFullyPopulated = false;
	/**
	 * Field mpObj.
	 */
	private Map<String,Object> mpObj;
	/**
	 * Field primitivesDefaultedForNullValue.
	 */
	private boolean primitivesDefaultedForNullValue = false;
	/**
	 * Field mappedFields.
	 */
	private Map<String, PropertyDescriptor> mappedFields;
	/**
	 * Field mappedProperties.
	 */
	private Set<String> mappedProperties;
	/**
	 * Field lstColumns.
	 */
	private List<String> lstColumns;
	/**
	 * Field mpFieldMeta.
	 */
	private Map<String,PropertyDescriptor> mpFieldMeta;
	/**
	 * Field mappedObject.
	 */
	private Object mappedObject;
	/**
	 * Field columnsCount.
	 */
	private int columnsCount;
	
	/**
	 * Method getMpObj.
	
	 * @return Map<String,Object> */
	public Map<String, Object> getMpObj() 
	{
		return mpObj;
	}

	/**
	 * Method setMpObj.
	 * @param mpObj Map<String,Object>
	 */
	public void setMpObj(Map<String, Object> mpObj) 
	{
		this.mpObj = mpObj;
	}

	/**
	 * Method setMappedFields.
	 * @param mappedFields Map<String,PropertyDescriptor>
	 */
	public void setMappedFields(Map<String, PropertyDescriptor> mappedFields) 
	{
		this.mappedFields = mappedFields;
	}

	/**
	 * Method getMappedProperties.
	
	 * @return Set<String> */
	public Set<String> getMappedProperties() 
	{
		return mappedProperties;
	}

	/**
	 * Method setMappedProperties.
	 * @param mappedProperties Set<String>
	 */
	public void setMappedProperties(Set<String> mappedProperties) 
	{
		this.mappedProperties = mappedProperties;
	}

	/**
	 * Method getLstColumns.
	
	 * @return List<String> */
	public List<String> getLstColumns() 
	{
		return lstColumns;
	}

	/**
	 * Method setLstColumns.
	 * @param lstColumns List<String>
	 */
	public void setLstColumns(List<String> lstColumns) 
	{
		this.lstColumns = lstColumns;
	}

	/**
	 * Method getMpFieldMeta.
	
	 * @return Map<String,PropertyDescriptor> */
	public Map<String, PropertyDescriptor> getMpFieldMeta() 
	{
		return mpFieldMeta;
	}

	/**
	 * Method setMpFieldMeta.
	 * @param mpFieldMeta Map<String,PropertyDescriptor>
	 */
	public void setMpFieldMeta(Map<String, PropertyDescriptor> mpFieldMeta)
	{
		this.mpFieldMeta = mpFieldMeta;
	}

	/**
	 * Method getMappedObject.
	
	 * @return Object */
	public Object getMappedObject() 
	{
		return mappedObject;
	}

	/**
	 * Method setMappedObject.
	 * @param mappedObject Object
	 */
	public void setMappedObject(Object mappedObject)
	{
		this.mappedObject = mappedObject;
	}

	/**
	 * Method getColumnsCount.
	
	 * @return int */
	public int getColumnsCount()
	{
		return columnsCount;
	}

	/**
	 * Method setColumnsCount.
	 * @param columnsCount int
	 */
	public void setColumnsCount(int columnsCount)
	{
		this.columnsCount = columnsCount;
	}

	/**
	 * Method setMappedClass.
	 * @param mappedClass Class<T>
	 */
	@Override public void setMappedClass(Class<T> mappedClass) 
	{
		if (this.mappedClass == null) {
			initialize(mappedClass);
		} else if (!(this.mappedClass.equals(mappedClass))){
			throw new InvalidDataAccessApiUsageException("The mapped class can not be reassigned to map to "
			+ mappedClass + " since it is already providing mapping for " + this.mappedClass);
		}// end if
	}

	/**
	 * Method initialize.
	 * @param mappedClass Class<T>
	 */
	@Override @SuppressWarnings({ "unchecked", "rawtypes" })
	protected void initialize(Class<T> mappedClass) 
	{
		this.mappedClass = mappedClass;
		mappedFields = new HashMap();
		mappedProperties = new HashSet();
		mpObj = new HashMap<String,Object>();
		mpObj.put("TypeName", "empty");
		if( this.mappedClass.getName().contains("Offer")){
			mpObj.put("TypeName", "empty");
		} 
		
		PropertyDescriptor[] pds = BeanUtils.getPropertyDescriptors(mappedClass); // property descriptor Array
		for (PropertyDescriptor pd : pds)
		if (pd.getWriteMethod() != null) {
			mappedFields.put(pd.getName().toLowerCase(), pd);
			String underscoredName = underscoreName(pd.getName()); // String
			if (!(pd.getName().toLowerCase().equals(underscoredName))) {
				mappedFields.put(underscoredName, pd);
			} 
			mappedProperties.add(pd.getName());
		} 
	}

	/**
	 * Method underscoreName.
	 * @param name String
	
	 * @return String */
	public String underscoreName(String name)
	{
		StringBuilder result = new StringBuilder(); 
		if ((name != null) && (name.length() > 0)) {
			result.append(name.substring(0, 1).toLowerCase());
			int nNameLen = name.length(); 
			for (int i = 1; i < nNameLen; ++i) {
				String s = name.substring(i, i + 1); 
				if (s.equals(s.toUpperCase())) {
					result.append('_');
					result.append(s.toLowerCase());
				} else {
					result.append(s);
				} 
			} 
		} 
		return result.toString();
	}

	/**
	 * Method setPrimitivesDefaultedForNullValue.
	 * @param primitivesDefaultedForNullValue boolean
	 */
	@Override public void setPrimitivesDefaultedForNullValue(boolean primitivesDefaultedForNullValue) 
	{
		this.primitivesDefaultedForNullValue = primitivesDefaultedForNullValue;
	}

	/**
	 * Method isPrimitivesDefaultedForNullValue.
	
	 * @return boolean */
	@Override public boolean isPrimitivesDefaultedForNullValue() 
	{
		return primitivesDefaultedForNullValue;
	}
	
	/**
	 * Method getColumnValue.
	 * @param rs ResultSet
	 * @param index int
	 * @param pd PropertyDescriptor
	 * @return Object  
	 * @throws SQLException 
	 */
	@Override protected Object getColumnValue(ResultSet rs, int index, PropertyDescriptor pd) throws SQLException 
	{
		return JdbcUtils.getResultSetValue(rs, index, pd.getPropertyType());
	}

	
	/**
	 * Method mapRow.
	 * @param rs ResultSet
	 * @param rowNumber int
	 * @return T   
	 * @throws SQLException  
	 * @see org.springframework.jdbc.core.RowMapper#mapRow(ResultSet, int)  
	 * @see org.springframework.jdbc.core.RowMapper#mapRow(ResultSet, int) */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public T mapRow(ResultSet rs, int rowNumber) throws SQLException 
	{
		PropertyDescriptor propDesc = null; 
		if( mappedClass.getName().contains("Offer")){
			propDesc = null;
		} 
		
		
		Set populatedProperties = (isCheckFullyPopulated()) ? new HashSet() : null; 
		int nCount = 1; 
		
		if(!(((String)mpObj.get("TypeName")).equals(mappedClass.getName()))){
			
			createColumnsDesc(mpObj, mappedClass, rs);
		} 
		
		mappedObject = BeanUtils.instantiateClass(mappedClass);
		BeanWrapper bw = new BeanWrapperImpl(mappedObject); 
		
		for(String column :lstColumns) {
			propDesc = mpFieldMeta.get(column);
			if (propDesc != null) {	
				try {
					Object value = getColumnValue(rs, nCount, propDesc); 
					if ((logger.isDebugEnabled()) && (rowNumber == 0)) {
						logger.debug("Mapping column '" + column + 
						"' to property '" + propDesc.getName() + "' of type "
						+ propDesc.getPropertyType());
					} 
					try {
						bw.setPropertyValue(propDesc.getName(), value);
					} catch (TypeMismatchException e) {
						if ((value == null) && (primitivesDefaultedForNullValue)) {
							logger.debug("Intercepted TypeMismatchException"
							+ " for row " + rowNumber + " and column '"
							+ column + "' with value " + value + 
							" when setting property '" + propDesc.getName()
							+ "' of type " + propDesc.getPropertyType() + 
							" on object: " + mappedObject);
						} else {
							throw e;
						} 
					}
					if (populatedProperties != null){
						populatedProperties.add(propDesc.getName());
					}
				} catch (NotWritablePropertyException ex) {
					throw new DataRetrievalFailureException(
					"Unable to map column " + column + " to property " + propDesc.getName(), ex);
				}
			} 
			nCount++;
		}
			
		if ((populatedProperties != null) && (!(populatedProperties.equals(mappedProperties)))) {
			throw new InvalidDataAccessApiUsageException(
			"Given ResultSet does not contain all fields necessary to populate object of class ["
			+ mappedClass + "]: " + mappedProperties);
		} 

		return (T) mappedObject;
	}
	
	/**
	 * Method createColumnsDesc.
	 * @param mpObj Map<String,Object>
	 * @param source Class<T>
	 * @param rs ResultSet
	
	 * @throws SQLException */
	private void createColumnsDesc(Map<String, Object> mpObj, Class<T> source, ResultSet rs) throws SQLException 
	{
		
		mpObj.put("TypeName", mappedClass.getName());
 
		lstColumns = new ArrayList<>();
		mpFieldMeta  = new HashMap<>();
		
		
		ResultSetMetaData rsmd = rs.getMetaData(); 
		int columnCount = rsmd.getColumnCount(); 

		for (int index = 1; index <= columnCount; ++index) {
			String column = JdbcUtils.lookupColumnName(rsmd, index); 

			lstColumns.add(column);
			mpFieldMeta.put(column, mappedFields
			.get(column.replace(" ", "").toLowerCase()));
		} 
	}
	
	/**
	 * Method setCheckFullyPopulated.
	 * @param checkFullyPopulated boolean
	 */
	@Override public void setCheckFullyPopulated(boolean checkFullyPopulated) 
	{
		this.checkFullyPopulated = checkFullyPopulated;
	}

	/**
	 * Method isCheckFullyPopulated.
	
	 * @return boolean */
	@Override public boolean isCheckFullyPopulated() 
	{
		return checkFullyPopulated;
	}

}

