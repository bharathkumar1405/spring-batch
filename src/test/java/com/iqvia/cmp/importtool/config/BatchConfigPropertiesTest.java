package com.iqvia.cmp.importtool.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class BatchConfigPropertiesTest {

	@Mock
	private BatchConfigProperties batchConfigProperties;

	public void setup() {

		// Initialize mocks
		MockitoAnnotations.openMocks(this);
		
		// Define mock behavior for BatchConfigProperties
		when(batchConfigProperties.partitionSize()).thenReturn(2);
		when(batchConfigProperties.chunkSize()).thenReturn(2);
		when(batchConfigProperties.retryLimit()).thenReturn(2);
		when(batchConfigProperties.ignoredFilenames()).thenReturn(List.of("-.exe"));

	}

	//@Test
	public void testBatchConfigPropertiesInitialization() {
		
		// Test if the values are correctly mocked and returned
		assertEquals(2, batchConfigProperties.partitionSize());
		assertEquals(2, batchConfigProperties.chunkSize());
		assertEquals(2, batchConfigProperties.retryLimit());
		assertEquals(List.of("-.exe"),batchConfigProperties.ignoredFilenames());
		
		//verify the interaction with the mocked object
		verify(batchConfigProperties.partitionSize());
		verify(batchConfigProperties.chunkSize());
		verify(batchConfigProperties.retryLimit());
		verify(batchConfigProperties.ignoredFilenames());

	}
}
