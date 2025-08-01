package com.iqvia.cmp.importtool.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iqvia.cmp.importtool.util.CsvFileReadUtil;

@WebMvcTest(CSVController.class)
public class CSVControllerTest {

	Logger log = LoggerFactory.getLogger(CSVController.class);

	@Autowired
	private MockMvc mockMvc;

	private ObjectMapper objectMapper;

	@InjectMocks
	CSVController cSVController;

	@BeforeEach
	public void setUp() throws IOException {
		MockitoAnnotations.openMocks(this);
		objectMapper = new ObjectMapper();
	}

	@Test
	public void testGetCSVHeaders_Success() throws Exception {

		log.info("Starting testGetCSVHeaders_Success test...");
		String resourcePath = getClass().getClassLoader().getResource("input 1.csv").getPath();
		String decodedPath = URLDecoder.decode(resourcePath, StandardCharsets.UTF_8.toString());
		final String finalPath = decodedPath.startsWith("/") ? decodedPath.substring(1) : decodedPath;
		Path path = Paths.get(finalPath);
		
		if (!Files.exists(path)) {
			throw new IOException("File not found: " + finalPath);
		}
		List<String> headers = List.of("Relative Path", "File Name", "Document Title", "Version", "Sponsor");
		
		log.info("Mocking readCSVHeaders to return headers: {}", headers);
		try (MockedStatic<CsvFileReadUtil> mocked = Mockito.mockStatic(CsvFileReadUtil.class)) {
			mocked.when(() -> CsvFileReadUtil.readCSVHeaders(finalPath)).thenReturn(headers);
			log.debug("Successfully mocked CsvFileReadUtil.readCSVHeaders method.");
		}
		
		MvcResult result = mockMvc.perform(
				get("/api/getCSVHeaders").param("encoded_file_path", finalPath).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andReturn();

		String responseContent = result.getResponse().getContentAsString();
		log.info("Received response: {}", responseContent);

		String expectedContent = objectMapper.writeValueAsString(headers);
		log.info("Expected response: {}", expectedContent);

		String sanitizedExpected = sanitizeJson(expectedContent);
		String sanitizedResponse = sanitizeJson(responseContent);
		log.debug("Sanitized expected content: {}", sanitizedExpected);
		log.debug("Sanitized actual response content: {}", sanitizedResponse);
		assertEquals(sanitizedExpected, sanitizedResponse);
		log.info("Assertion passed: expected headers match actual headers.");
	}

	@Test
	public void testGetCSVHeaders_FileNotFound() throws Exception {
		log.info("Starting testGetCSVHeaders_FileNotFound test...");

		String invalidPath = "invalid/path/to/nonexistent.csv";
		mockMvc.perform(get("/api/getCSVHeaders").param("encoded_file_path", invalidPath)
				.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isNotFound());
		log.info("Successfully tested file not found scenario.");
	}

	@Test
	public void testGetCSVHeaders_ExceptionHandling() throws Exception {
		log.info("Starting testGetCSVHeaders_ExceptionHandling test...");
		String resourcePath = getClass().getClassLoader().getResource("input 1.csv").getPath();
		String decodedPath = URLDecoder.decode(resourcePath, StandardCharsets.UTF_8.toString());
		final String finalPath = decodedPath.startsWith("/") ? decodedPath.substring(1) : decodedPath;

		try (MockedStatic<CsvFileReadUtil> mocked = Mockito.mockStatic(CsvFileReadUtil.class)) {
			mocked.when(() -> CsvFileReadUtil.readCSVHeaders(finalPath))
					.thenThrow(new RuntimeException("Error reading CSV"));
			log.debug("Successfully mocked CsvFileReadUtil.readCSVHeaders method to throw an exception.");

			mockMvc.perform(get("/api/getCSVHeaders").param("encoded_file_path", finalPath)
					.contentType(MediaType.APPLICATION_JSON)).andExpect(status().isInternalServerError())
					.andDo(result -> {

						log.info("Response content: {}", result.getResponse().getContentAsString());
					});
		}
		log.info("Successfully tested exception handling scenario.");
	}

	private String sanitizeJson(String json) {
		return json.replaceAll("[^\\x20-\\x7E]", "").trim();
	}

	// @Test
	public void testGetCSV() throws Exception {

		String resourcePath = getClass().getClassLoader().getResource("input 1.csv").getPath();

		String decodedPath = URLDecoder.decode(resourcePath, StandardCharsets.UTF_8.toString());

		final String finalPath = decodedPath.startsWith("/") ? decodedPath.substring(1) : decodedPath;
		Map<String, Object> jsonobj = new HashMap<>();
		jsonobj.put("migrationJobId", 1);
		jsonobj.put("migrationVersionId", 100);
		jsonobj.put("jobDescription", "Migration Job Description");
		jsonobj.put("sourceConnectorName", "SourceConnector");
		jsonobj.put("destConnectorName", "DestinationConnector");
		jsonobj.put("otcsObjectId", "OTCS123");
		jsonobj.put("csvFileMigration", "FileMigration.csv");
		jsonobj.put("sourcePath", "/source/path");
		jsonobj.put("absolutePathInCsv", "/absolute/csv/path");
		jsonobj.put("csvLocationPath", "/csv/location/path");

		List<Map<String, Object>> jsonMetadataMapping = new ArrayList<>();

		Map<String, Object> mapping1 = new HashMap<>();
		mapping1.put("sourceAttribute", "header1");
		mapping1.put("destAttributeId", "id1");
		mapping1.put("destAttributeName", null);
		mapping1.put("categoryId", null);
		mapping1.put("otcsObjectId", null);

		Map<String, Object> mapping2 = new HashMap<>();
		mapping2.put("sourceAttribute", "header2");
		mapping2.put("destAttributeId", "id2");
		mapping2.put("destAttributeName", "Destination Name");
		mapping2.put("categoryId", "Category1");
		mapping2.put("otcsObjectId", "OTCS12345");

		jsonMetadataMapping.add(mapping1);
		jsonMetadataMapping.add(mapping2);

		jsonobj.put("jsonMetadataMapping", jsonMetadataMapping);

		jsonobj.put("jsonMetadataMapping", jsonMetadataMapping);
		jsonobj.put("skipDuplicates", false);
		ObjectMapper mapper = new ObjectMapper();
		String requestBody = mapper.writeValueAsString(jsonobj);

		ResponseEntity<String> response = cSVController.getCSV(finalPath, requestBody);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
	}

	@Test
	void testGetCSV_FileDoesNotExist() throws Exception {
		String encodedFilePath = "invalid/path/to/csvfile.csv";
		String metaDataMapping = "{\"sourceAttribute\":\"header1\",\"destAttributeId\":\"id1\"}";

		ResponseEntity<String> response = cSVController.getCSV(encodedFilePath, metaDataMapping);

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertEquals("", response.getBody());
	}

}