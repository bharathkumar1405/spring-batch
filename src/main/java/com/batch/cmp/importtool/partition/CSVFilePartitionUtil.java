package com.iqvia.cmp.importtool.partition;

import com.iqvia.cmp.importtool.util.CsvFileReadUtil;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ExecutionContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.iqvia.cmp.importtool.util.Constants.*;

public class CSVFilePartitionUtil {

    public static final Logger log = LoggerFactory.getLogger(CSVFilePartitionUtil.class);

    private CSVFilePartitionUtil() {
    }

    public static Map<String, ExecutionContext> filePartition(String connectorName, ScheduledMigrationJobsVO jobParameters,
                                                              int gridSize) {
        Map<String, ExecutionContext> result = new HashMap<>();
        List<MigrationJobRequestItem> csvList = CsvFileReadUtil.csvFileReader(jobParameters);

        int totalLines = csvList.size();
        int partitions = (int) Math.ceil((double) totalLines / (double) gridSize);
        log.info("{} lines file split in to {} partitions with {} lines in each partition", totalLines, partitions, gridSize);
        int i = 0;
        for (int  thread = 0;i < totalLines;thread++) {
            ExecutionContext context = new ExecutionContext();
            Map<String, Object> contextMap = new HashMap<>();
            int end =Math.min(i + gridSize, totalLines);
            List<MigrationJobRequestItem> chunk = csvList.subList(i, end);
            keepVersioninSameChunk(csvList, chunk, totalLines, end);
            contextMap.put(SOURCE_PATH_LIST, new ArrayList<>(chunk));

            context.putString(THREAD_NAME, THREAD + thread);
            context.putString(CONNECTOR, connectorName);
            context.put(CONTEXT_MAP, contextMap);
            i = end;
            result.put(PARTITION + thread, context);
            log.info("Files Partition {}", context);
        }

        return result;
    }

    // Ensure that directories with consecutive versions stay together
    private static void keepVersioninSameChunk(List<MigrationJobRequestItem> csvList, List<MigrationJobRequestItem> currentChunk,
                                               int totalSize, int end) {
        while (end < totalSize && !currentChunk.isEmpty()) {
            MigrationJobRequestItem lastInChunk = currentChunk.get(currentChunk.size() - 1);
            MigrationJobRequestItem next = csvList.get(end);
            if (lastInChunk.getDocumentTitle().equals(next.getDocumentTitle())
                    && Integer.parseInt(next.getVersion()) == (Integer.parseInt(lastInChunk.getVersion()) + 1)) {
                currentChunk.add(next);
                end++;
            } else {
                break;
            }
        }
    }

}
