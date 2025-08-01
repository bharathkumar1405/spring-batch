package com.iqvia.cmp.importtool.dao;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;

import com.iqvia.cmp.importtool.controller.CSVController;
import com.iqvia.cmp.importtool.dao.sp.GenericSP;
import com.iqvia.cmp.importtool.helper.DAOHelper;
import com.iqvia.cmp.importtool.response.SourceConnectorTypesResponse;
import com.iqvia.cmp.importtool.util.DBConstants;
import com.iqvia.cmp.importtool.vo.GenericSPVO;
import com.iqvia.cmp.importtool.vo.SourceConnectorTypesVO;

import oracle.jdbc.OracleTypes;

import java.util.*;

@WebMvcTest(MigrationDAO.class)
public class MigrationDAOTest {

	@MockBean
	@Qualifier("elvisJdbcTemplate")
	private JdbcTemplate elvisJdbcTemplate;

	@MockBean
	private GenericSP genericSP;

	@MockBean
	private DAOHelper daoHelper;

	@InjectMocks
	private MigrationDAO migrationDAO;

	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	public void testFetchSourceConnectorTypes() {
		// Arrange
		SourceConnectorTypesVO mockSourceConnectorTypesVO = new SourceConnectorTypesVO();
		// Set up your mock object properties as needed here//
		// mockSourceConnectorTypesVO.setSomeProperty(value);// Create a mocked
		// GenericSPVO
		GenericSPVO mockGenericSPVO = mock(GenericSPVO.class);
		
 
        // Create a list of output parameters
        List<GenericSPVO> lstGenericOutputSPVO = new ArrayList<>();
        lstGenericOutputSPVO.add(createGenericSPVO("outputCursor", OracleTypes.CURSOR, new MyResultSetExtractor()));
        
	     // Mock DAOHelper to return the output parameters
        when(daoHelper.getSpCommonOutParams()).thenReturn(lstGenericOutputSPVO);
		
		// Define behavior for daoHelper
		when(daoHelper.setSpOutputParameter(anyString(), anyInt(), any())).thenReturn(mockGenericSPVO);
		// Create a map to simulate the results
		Map<String, Object> results = new HashMap<>();
		results.put(DBConstants.OUT_RETURN_SOURCE_CONNECTOR_TYPES, List.of(mockSourceConnectorTypesVO));
		// Simulate the execute method of the GenericSP
		when(genericSP.execute(anyList())).thenReturn(results);
		// Act
		SourceConnectorTypesResponse response = migrationDAO.fetchSourceConnectorTypes();
		// Assert
		assertNotNull(response);
		// Add more assertions as necessary to verify the response contains expected
		// values
	}
	
}