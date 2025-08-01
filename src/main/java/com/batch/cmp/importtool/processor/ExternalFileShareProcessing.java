package com.iqvia.cmp.importtool.processor;

import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import static com.iqvia.cmp.importtool.util.Constants.DESTINATION_PATH;

public class ExternalFileShareProcessing<ImportToolJobInput,ImportToolJobOutput> implements ItemProcessor<ImportToolJobInput,ImportToolJobOutput>{

	Logger log= LoggerFactory.getLogger(getClass());

    public ExternalFileShareProcessing(Map<String, Object> contextMap) {
        String destinationPath = (String) contextMap.get(DESTINATION_PATH);
	}
	@Override
	public ImportToolJobOutput process(ImportToolJobInput item) throws IOException {
		Map<String, String> map = new HashMap<>();
		MigrationJobRequestItem request = (MigrationJobRequestItem) item;
		Path targetPath = Paths.get(Paths.get(request.getSourceFilePath()).relativize(Paths.get(request.getSourceFilePath())).toString());


		log.info("ExternalFileShareProcessing -> Logic to process to local {} ", item);

		//Files.createDirectories(Paths.get(request.destinationOtcsObjectId()));

        // Move file to the local destinationOtcsObjectId
		//Files.copy(Paths.get(request.getSourceFilePath()+"\\"+request.getFilename()),
		//		Paths.get(request.destinationOtcsObjectId()+"\\"+request.getFilename()));
		log.info("ExternalFileShareProcessing -> File moved to local destinationOtcsObjectId: {}", targetPath);
		map.put(request.getSourceFilePath(), targetPath.toString());
		//importToolJobOutput.setOutput(map);
		return (ImportToolJobOutput) item;
	}
	

}
