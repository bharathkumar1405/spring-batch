package com.iqvia.cmp.importtool.dao.sp;

import com.iqvia.cmp.importtool.vo.GenericSPVO;
import org.hibernate.dialect.OracleTypes;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.object.StoredProcedure;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GenericSP extends StoredProcedure {

	/**
	 * GenericSP Constructor
	 * @param jdbcTemplate
	 * @param sprocName
	 * @param lstGenericInputSPVO List<GenericInputSPVO>
	 * @param lstGenericOutputSPVO List<GenericOutputSPVO>
	 */
	@SuppressWarnings("rawtypes")
	public GenericSP(JdbcTemplate jdbcTemplate, 
	String sprocName, 
	List<GenericSPVO> lstGenericInputSPVO, 
	List<GenericSPVO> lstGenericOutputSPVO) 
	 {  
		 super(jdbcTemplate, sprocName);
 
		 declareInputParameters(lstGenericInputSPVO);
		 if(lstGenericOutputSPVO!=null){
			 for (GenericSPVO genericOutputSPVO : lstGenericOutputSPVO) {
//				 if(genericOutputSPVO.getParameterType() == OracleTypes.STRUCT){
//					 declareParameter(
//					new SqlOutParameter(genericOutputSPVO.getParameterName(),
//					genericOutputSPVO.getParameterType(),
//					genericOutputSPVO.getParameterTblOrTypName(), 
//					genericOutputSPVO.getParameterSqlReturnStruct()));
//				}
//			 else 
				 if(genericOutputSPVO.getParameterType() == OracleTypes.CURSOR){
					if (genericOutputSPVO.getParameterCursorMapper() instanceof ResultSetExtractor ) {
						declareParameter(new SqlOutParameter(genericOutputSPVO.getParameterName(), 
								genericOutputSPVO.getParameterType(), 
								(ResultSetExtractor)genericOutputSPVO.getParameterCursorMapper()));
					} else {
						declareParameter(new SqlOutParameter(genericOutputSPVO.getParameterName(), 
								genericOutputSPVO.getParameterType(), 
								(RowMapper)genericOutputSPVO.getParameterCursorMapper()));
					}
 
				}else{
					declareParameter(new SqlOutParameter(genericOutputSPVO.getParameterName(),
					genericOutputSPVO.getParameterType()));
				}
			 }
		 } // end if
		 compile(); 
	}

	private void declareInputParameters(List<GenericSPVO> lstGenericInputSPVO) {
		if (lstGenericInputSPVO != null) {
			for (GenericSPVO genericInputSPVO : lstGenericInputSPVO) {
//				if (genericInputSPVO.getParameterType() == OracleTypes.STRUCT
//						|| genericInputSPVO.getParameterType() == OracleTypes.ARRAY) {
//					declareParameter(new SqlParameter(genericInputSPVO.getParameterName(),
//							genericInputSPVO.getParameterType(), genericInputSPVO.getParameterTblOrTypName()));
//				} else {
					declareParameter(
							new SqlParameter(genericInputSPVO.getParameterName(), genericInputSPVO.getParameterType()));
//				} // end if
			}
		} // end if
	}

	/**
		 * GenericSP Constructor
		 * @param jdbcTemplate
		 * @param sprocName
		 * @param lstGenericInputSPVO List<GenericInputSPVO>
		 * @param lstGenericOutputSPVO List<GenericOutputSPVO>
		 * @param lstGenericInputSPVONext List<GenericInputSPVO>
		 */
		public GenericSP(JdbcTemplate jdbcTemplate, 
		String sprocName, 
		List<GenericSPVO> lstGenericInputSPVO, 
		List<GenericSPVO> lstGenericOutputSPVO,
		List<GenericSPVO> lstGenericInputSPVONext) 
		 {  
			 super(jdbcTemplate, sprocName);
	 
			 declareInputParameters(lstGenericInputSPVO);
			 if(lstGenericOutputSPVO!=null){
				 for (GenericSPVO genericOutputSPVO : lstGenericOutputSPVO) {
					 declareOutParameters(genericOutputSPVO);
				 }
			 } // end if
			 declareInputParameters(lstGenericInputSPVONext);
			 compile(); 
		}

	@SuppressWarnings("rawtypes")
	private void declareOutParameters(GenericSPVO genericOutputSPVO) {
//		if (genericOutputSPVO.getParameterType() == OracleTypes.STRUCT) {
//			declareParameter(new SqlOutParameter(genericOutputSPVO.getParameterName(),
//					genericOutputSPVO.getParameterType(), genericOutputSPVO.getParameterTblOrTypName(),
//					genericOutputSPVO.getParameterSqlReturnStruct()));
//		} else 
		if (genericOutputSPVO.getParameterType() == OracleTypes.CURSOR) {
			declareParameter(new SqlOutParameter(genericOutputSPVO.getParameterName(),
					genericOutputSPVO.getParameterType(), (RowMapper) genericOutputSPVO.getParameterCursorMapper()));
		} else {
			declareParameter(
					new SqlOutParameter(genericOutputSPVO.getParameterName(), genericOutputSPVO.getParameterType()));
		}
	}

	/**
		 * GenericSP Constructor : used for only function call. 
		 * First Out parameter needs to be return parameter from function. 
		 * @param jdbcTemplate
		 * @param sprocName
		 * @param lstGenericInputSPVO List<GenericInputSPVO>
		 * @param lstGenericOutputSPVO List<GenericOutputSPVO>
		 * @param function true/false
		 */
		@SuppressWarnings({ "rawtypes" })
		public GenericSP(JdbcTemplate jdbcTemplate, 
		String sprocName, 
		List<GenericSPVO> lstGenericInputSPVO, 
		List<GenericSPVO> lstGenericOutputSPVO,
		boolean function) 
		 {  
			 super(jdbcTemplate, sprocName);
			 if(lstGenericOutputSPVO!=null){
				 /**
				  * LOG.debug("lstGenericOutputSPVO size::"+lstGenericOutputSPVO.size());
				  */
				 int count = 0;
				 for (GenericSPVO genericOutputSPVO : lstGenericOutputSPVO) {
//					 if(genericOutputSPVO.getParameterType() == OracleTypes.STRUCT){
//						count++;
//						 declareParameter(
//						new SqlOutParameter(genericOutputSPVO.getParameterName(),
//						genericOutputSPVO.getParameterType(),
//						genericOutputSPVO.getParameterTblOrTypName(), 
//						genericOutputSPVO.getParameterSqlReturnStruct()));
//					}else 
					if(genericOutputSPVO.getParameterType() == OracleTypes.CURSOR){
						count++;
						 declareParameter(new SqlOutParameter(genericOutputSPVO.getParameterName(), 
						genericOutputSPVO.getParameterType(), 
						(RowMapper)genericOutputSPVO.getParameterCursorMapper()));
					}else{
						count++;
						declareParameter(new SqlOutParameter(genericOutputSPVO.getParameterName(),
						genericOutputSPVO.getParameterType()));
					} // end if
					if(count == 1)
						break;
				 }
			 } // end if
	 
			 declareInputParameters(lstGenericInputSPVO);
			 int nCount = 0; // int
			 if(lstGenericOutputSPVO!=null){
				 /**
				  * LOG.debug("lstGenericOutputSPVO size::"+lstGenericOutputSPVO.size());
				  */
				 for (GenericSPVO genericOutputSPVO : lstGenericOutputSPVO) {
					 if(nCount>0){
						 declareOutParameters(genericOutputSPVO);
					 } // end if
					 nCount++;
				 }
			 } // end if
			 setFunction(function);
			 compile(); 
		}

	/**
	 * GenericSP
	 * 
	 * @param lstGenericInputSPVO List<GenericInputSPVO>
	 * @return Map
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map execute(List<GenericSPVO> lstGenericInputSPVO) {
		Map in = new HashMap(); // map
		if (lstGenericInputSPVO != null) {
			updateInOutParameters(lstGenericInputSPVO, in);

			return this.execute(in);
		} else {
			return this.execute();
		} // end if
	}

	/**
	 * GenericSP
	 * 
	 * @param lstGenericInputSPVO    List<GenericInputSPVO>
	 * @param lstGenericInOutputSPVO
	 * @return Map
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public Map execute(List<GenericSPVO> lstGenericInputSPVO, List<GenericSPVO> lstGenericInOutputSPVO) {
		Map in = new HashMap(); // map
		if (lstGenericInputSPVO != null && lstGenericInOutputSPVO != null) {
			updateInOutParameters(lstGenericInputSPVO, in);
			updateInOutParameters(lstGenericInOutputSPVO, in);

			return this.execute(in);
		} else {
			return this.execute();
		} // end if
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private void updateInOutParameters(List<GenericSPVO> lstGenericInputSPVO, Map in) {
		for (GenericSPVO genericInputSPVO : lstGenericInputSPVO) {
//			if (genericInputSPVO.getParameterType() == OracleTypes.STRUCT) {
//				in.put(genericInputSPVO.getParameterName(), genericInputSPVO.getSqlStructValue());
//			} else if (genericInputSPVO.getParameterType() == OracleTypes.ARRAY) {
//				if (genericInputSPVO.getSqlStructArrValue() != null) {
//					in.put(genericInputSPVO.getParameterName(), genericInputSPVO.getSqlStructArrValue());
//				} else {
//					in.put(genericInputSPVO.getParameterName(), genericInputSPVO.getSqlArrayValue());
//				} // end if
//			} else {
				in.put(genericInputSPVO.getParameterName(), genericInputSPVO.getParameterValue());
//			} // end if
		}
	}

	/**
	 * @return String
	 */
	public String toString() {
		return "String";
	}

	/**
	 * Method readObject.
	 * 
	 * @param in ObjectInputStream
	 * @throws IOException
	 * @throws ClassNotFoundException
	 */
	private final void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
		throw new IOException("Non-deserializable class");
	}

}
