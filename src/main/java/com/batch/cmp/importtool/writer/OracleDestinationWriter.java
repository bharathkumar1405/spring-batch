package com.iqvia.cmp.importtool.writer;

import com.iqvia.cmp.importtool.dao.MigrationDAO;
import com.iqvia.cmp.importtool.request.JobReconciliationRecordsRequest;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.iqvia.cmp.importtool.util.MigrationJobUtil.getJobReconciliationRecordsRequest;

public class OracleDestinationWriter<O> implements ItemWriter<O> {

 
    public static final Logger log= LoggerFactory.getLogger(OracleDestinationWriter.class);

    private MigrationDAO migrationDAO;
    public OracleDestinationWriter(Map<String, Object> contextMap) {
    }

    @Autowired
    public void inject(MigrationDAO migrationDAO){
        this.migrationDAO =migrationDAO;
    }

	@Override
	public void write(Chunk<? extends O> chunk) throws Exception {
        log.info("write DB {}",chunk);
        List<JobReconciliationRecordsRequest> successList = new ArrayList<>();
        for (Object items:chunk.getItems()){
            if(items instanceof  MigrationJobRequestItem migrationJobRequestItem) {
                JobReconciliationRecordsRequest success = getJobReconciliationRecordsRequest(migrationJobRequestItem,null);
                successList.add(success);
            }
        }
        log.info("Success items size in chunk {}",successList.size());
        if(!successList.isEmpty()) {
            migrationDAO.writeReconciliationReport(successList);
        }

	}


}
