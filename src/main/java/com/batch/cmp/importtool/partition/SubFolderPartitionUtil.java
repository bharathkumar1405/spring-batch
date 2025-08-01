package com.iqvia.cmp.importtool.partition;

import com.iqvia.cmp.importtool.util.FileReaderUtil;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ExecutionContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.iqvia.cmp.importtool.util.Constants.*;

public class SubFolderPartitionUtil {

    public static Logger log = LoggerFactory.getLogger(CSVFilePartitionUtil.class);

    public static Map<String, ExecutionContext> subFolderPartition(String connectorName,
                                                                   ScheduledMigrationJobsVO jobParameters) {
        Map<String, ExecutionContext> result = new HashMap<>();

        List<String> listOfSubfolders = FileReaderUtil.getSubFolders(jobParameters.getSourcePath(),
                FileReaderUtil.getReadEmptyFolders());
        for (int i = 0; i<listOfSubfolders.size(); i++) {
            ExecutionContext context = new ExecutionContext();

            Map<String, String> contextMap = new HashMap<>();
            contextMap.put(SOURCE_PATH, listOfSubfolders.get(i));

            context.putString(THREAD_NAME, THREAD + i);
            context.putString(CONNECTOR, connectorName);
            context.put(CONTEXT_MAP, contextMap);

            log.info("Directory Partition {}", context);

            result.put(PARTITION + i, context);
        }
        return result;
    }
}
