package com.iqvia.cmp.importtool.vo;

import java.io.IOException;
import java.io.ObjectInputStream;

public class GenericSPVO {

	/**
	 * Field parameterName.
	 */
	private String parameterName;
	/**
	 * Field parameterType.
	 */
	private Integer parameterType = null;
	/**
	 * Field parameterValue.
	 */
	private Object parameterValue;
	/**
	 * Field parameterTblOrTypName.
	 */
	private String parameterTblOrTypName;
	/**
	 * @return the parameterCursorMapper
	 */
	public Object getParameterCursorMapper()
	{
		return parameterCursorMapper;
	}
	/**
	 * @param parameterCursorMapper the parameterCursorMapper to set
	 */
	public void setParameterCursorMapper(Object parameterCursorMapper)
	{
		if(parameterCursorMapper!=null) {
			this.parameterCursorMapper = parameterCursorMapper;
		} 
	}
	/**
	 * Field parameterCursorMapper.
	 */
	private Object parameterCursorMapper;
	
	
	/**
	
	 * @return the parameterName */
	public String getParameterName()
	{
		return parameterName;
	}
	/**
	 * @param parameterName the parameterName to set
	 */
	public void setParameterName(String parameterName)
	{
		if(parameterName!=null) {
			this.parameterName = parameterName;
		} // end if
	}
	/**
	
	 * @return the parameterType */
	public Integer getParameterType()
	{
		return parameterType;
	}
	/**
	 * @param parameterType the parameterType to set
	 */
	public void setParameterType(Integer parameterType)
	{
		if(parameterType!=null) {
			this.parameterType = parameterType;
		} // end if
	}
	/**
	
	 * @return the parameterTblOrTypName */
	public String getParameterTblOrTypName()
	{
		return parameterTblOrTypName;
	}

	/**
	
	 * @return the parameterValue */
	public Object getParameterValue()
	{
		return parameterValue;
	}
	/**
	 * @param parameterValue the parameterValue to set
	 */
	public void setParameterValue(Object parameterValue)
	{
		if(parameterValue!=null) {
			this.parameterValue = parameterValue;
		} 
	}

	/** (non-Javadoc)
	 * @see java.lang.Object#toString()
	 * @return String
	 */
	@Override
	public String toString()
	{
		return "GenericInputSPVO [parameterName=" + parameterName + ", parameterType=" + parameterType
		+ ", parameterValue=" + parameterValue + ", parameterTblOrTypName=" + parameterTblOrTypName
		+ ", parameterCursorMapper="
		+ parameterCursorMapper + "]";
	}
	
	/**
	 * Method readObject.
	 * @param stream ObjectInputStream
	 * @throws IOException
	 * @throws ClassNotFoundException
	 **/
	private final void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException
	{
		if(stream!=null) {
			parameterName = (String) stream.readObject();
			parameterType = (Integer) stream.readObject();			
		} 
	}
}
