package com.iqvia.cmp.importtool.util;

import com.iqvia.cmp.importtool.dto.JsonMetadataMappingDTO;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.iqvia.cmp.importtool.util.Constants.*;
import static com.iqvia.cmp.importtool.util.FileReaderUtil.checkFileExistOrThrowException;

@Component
public class CsvFileReadUtil {

	public static final Logger log = LoggerFactory.getLogger(CsvFileReadUtil.class);

	public static List<String> readCSVHeaders(String csvFile) {
		try (Stream<String> lines = Files.lines(Path.of(csvFile))){
			return lines.findFirst()// Get the first line
					.map(headerLine -> List.of(headerLine.split(",")))			// Split by commas
					.stream()			// Convert to stream
					.flatMap(List::stream)// Flatten the list of headers
					.map(String::trim)// Trim whitespace
					.toList();
		} catch (IOException e) {
			log.error("Error Occurred while Reading CSV File {}",csvFile,e); // Handle the exception
		}
		return List.of(); // Return an empty list if there's an error
	}

	public static List<MigrationJobRequestItem> csvFileReader(ScheduledMigrationJobsVO jobParameters) {
		String csvFilePath = jobParameters.getCsvLocationPath();
		csvFilePath = getRelativePath(jobParameters.getSourcePath(), csvFilePath,null);
		List<JsonMetadataMappingDTO> jsonMetadataMapping = new ArrayList<>();

		if (jobParameters.getJsonMetadataMapping() != null) {
			jsonMetadataMapping = ObjectMapperUtil.parseJsonToList(jobParameters.getJsonMetadataMapping(),
					JsonMetadataMappingDTO.class);
		}
		boolean fileFound = checkFileExistOrThrowException(csvFilePath);
		log.info("File found {} and Reading file from {}",fileFound,csvFilePath);

		List<MigrationJobRequestItem> inputVoList = new ArrayList<>();

		// Read the CSV file
		try (CSVParser csvParser = new CSVParser(new FileReader(csvFilePath),
				CSVFormat.Builder.create().setHeader().setSkipHeaderRecord(true).build())) {


			Map<String,String> categoryMapping = jsonMetadataMapping.stream().
					collect(Collectors.toMap(JsonMetadataMappingDTO::getSourceAttribute,
							JsonMetadataMappingDTO::getDestAttributeId));
			categoryMapping.putAll(CSV_HEADERS_MAPPING);
			inputVoList = extractCSVLine(jobParameters, csvParser, categoryMapping);
		} catch (IOException e) {
			log.error("Error occurred while Reading file {}",e.getMessage());
			return new ArrayList<>();
        }

        // Return the list of InputVo objects
		return inputVoList;
	}

	private static List<MigrationJobRequestItem> extractCSVLine(ScheduledMigrationJobsVO jobParameters, CSVParser csvParser,
																Map<String, String> csvFileHeaderMapping) {
		// Get the headers from the CSV file
		Map<String, Integer> headerMap = csvParser.getHeaderMap();
		Set<String> headersSet = headerMap.keySet();

		Comparator<MigrationJobRequestItem> comparator = Comparator
				.comparing(MigrationJobRequestItem::getSourceFilePath)
				.thenComparing(MigrationJobRequestItem::getDocumentTitle)
				.thenComparing(MigrationJobRequestItem::getFilename)
				.thenComparing(MigrationJobRequestItem::getVersion);

		Set<MigrationJobRequestItem> csvLinesSet = new TreeSet<>(comparator);
		// Iterate through each record (row) in the CSV
		for (CSVRecord csvRecord : csvParser) {

			Map<String, String> attributeMap = new HashMap<>();
			MigrationJobRequestItem inputVo = null;
			String source = "";
			String filename = "";
			String version = "1";

			String documentTitle="";
			// Dynamically map each header and value
			try {
				for (String header : headersSet) {
					String fieldName = csvFileHeaderMapping.get(header);
					if (fieldName != null) {
						switch (fieldName) {
							case SOURCE_FILE_PATH_POJO:
								source = csvRecord.get(header);
								break;
							case DOCUMENT_TITLE_POJO:
								documentTitle = csvRecord.get(header);
								break;
							case FILENAME_POJO:
								filename = csvRecord.get(header);
								break;
							case VERSION_POJO:
								version = StringUtils.defaultIfBlank(csvRecord.get(header), "1");
								break;
							default:
								// If the header does not map to a POJO field, add to attributeMap4
								attributeMap.put(fieldName, csvRecord.get(header));
								break;
						}
					}
				}
			} catch (Exception e) {
				log.error("Exception while Reading CSV file {} error {}",csvRecord,e.getMessage());
			}
			filename = StringUtils.isNotBlank(documentTitle)?documentTitle:filename;
			source = getRelativePath(jobParameters.getSourcePath(), source, filename);
			inputVo = MigrationJobRequestItem.builder()
					.sourceFilePath(source)
					.documentTitle(documentTitle)
					.filename(filename)
					.version(version)
					.attributes(attributeMap).build();

			// Set the attributeMap for unmapped getAttributes
			csvLinesSet.add(inputVo); // Add to the tree Set with comparing
		}
		return List.copyOf(csvLinesSet);
	}

	private static String getRelativePath(String basePath, String source, String filename) {
		Path srcPath = Paths.get(source);
		if (StringUtils.isNotEmpty(basePath)) {
				srcPath = Paths.get(basePath).resolve(srcPath);
		}
		if(Files.isDirectory(srcPath) || !source.contains(".")) {
			srcPath = srcPath.resolve(Paths.get(filename));
		}
		return srcPath.normalize().toString();
	}

}
