package com.iqvia.cmp.importtool.service;

import com.iqvia.cmp.importtool.dto.*;
import com.iqvia.cmp.importtool.exception.DuplicateNodeException;
import com.iqvia.cmp.importtool.exception.OtcsServiceException;
import com.iqvia.cmp.importtool.exception.RestClientResponseException;
import com.iqvia.cmp.importtool.vo.MigrationJobRequestItem;
import com.iqvia.cmp.importtool.vo.ScheduledMigrationJobsVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static com.iqvia.cmp.importtool.util.Constants.*;
import static com.iqvia.cmp.importtool.util.FileReaderUtil.getFile;

@Service
public class OpenTextService {

    public static final Logger log = LoggerFactory.getLogger(OpenTextService.class);

    ElvisClient elvisClient;

    Map<String,String> paths =new ConcurrentHashMap<>();

    public OpenTextService(ElvisClient elvisClient) {
        this.elvisClient = elvisClient;
    }
    public MigrationJobRequestItem processRecord(MigrationJobRequestItem item, ScheduledMigrationJobsVO jobRequest) {
        //pick only Failed items in chunk in Retry attempts
        if(StringUtils.isNotBlank(item.getOtcsObjectId())){
            return item;
        }
        return processEmptyObjectIdItems(item,jobRequest);
    }

    public MigrationJobRequestItem processEmptyObjectIdItems(MigrationJobRequestItem item, ScheduledMigrationJobsVO jobRequest) {
        try {
            String parentId = getParentId(item.getSourceFilePath(),jobRequest);
            item.setOtcsParentId(parentId);
            OtcsRequest request = createFileRequest(item, parentId);
            OtcsResponse map =  elvisClient.createFile(request);
            Data.Properties res = map.getResults().getData().getProperties();
            item.setOtcsObjectId(res.getId().toString());
            log.info("Response from Otcs {}",res);
        }catch (RestClientResponseException e) {
            throw new OtcsServiceException("Failed Processing OpenTextService "+ e.getMessage(),e);
        }catch (DuplicateNodeException e){
            log.info("Duplicate file Found {}", item.getFilename());
            handleDuplicateNodes(item, jobRequest, e);
        }
        return item;
    }

    private void handleDuplicateNodes(MigrationJobRequestItem item, ScheduledMigrationJobsVO jobRequest, DuplicateNodeException e) {
        if(jobRequest.isSkipDuplicates()) {
            log.info("Skipping duplicate file {}", item.getFilename());
            throw new DuplicateNodeException("Log duplicate File "+ item.getFilename(), e, e.getStatusCode());
        }else{
            createVersionOfDocument(item);
        }
    }


    @SuppressWarnings("unchecked")
    private void createVersionOfDocument(MigrationJobRequestItem item) {
        String objectId = getObjectIdOfFile(item);
        Map<String,Object> data =elvisClient.getLatestVersion(objectId);
        int latestVersion = Integer.parseInt(((Map<String,Object>)data.get("data")).get("version_number").toString());
        int currentVersion = Integer.parseInt(item.getVersion());
        log.info("The latestVersion version [{}] and current version [{}] file {}",
                latestVersion,item.getVersion(),item.getDocumentTitle());
        if(latestVersion+1 == currentVersion) {
            OtcsRequest req = OtcsRequest.builder()
                .file(getFile(item.getSourceFilePath())).build();
                OtcsResponse response = elvisClient.addVersionOfNode(objectId, req);
                Data resp =response.getResults().getData();
                item.setOtcsObjectId(resp.getProperties().getId().toString());
                log.info("Added version [{}] of file for object Id {}", resp.getVersions().getVersionNumber(),objectId);
        }else{
            String message = String.format("Version previous [%s] current [%s] for file %s",
                    latestVersion,currentVersion,item.getDocumentTitle());
            log.info(message);
            throw new OtcsServiceException(message);
       }
    }

    private String getObjectIdOfFile(MigrationJobRequestItem item) {
        log.info("Getting Otcs ObjectId of file at parent ID {} file {}",item.getOtcsParentId(),item.getDocumentTitle());
        Map<String, Object> params = new HashMap<>();
        params.put(WHERE_TYPE, OTCS_FILE_TYPE_144);
        params.put(WHERE_NAME, item.getDocumentTitle());
        OtcsDirResponse map = elvisClient.getAllNodes(item.getOtcsParentId(),params);
        Data.Properties res = map.getResults().get(0).getData().getProperties();
        return String.valueOf(res.getId());
    }

    private static OtcsRequest createFileRequest(MigrationJobRequestItem item, String parentId) {
        OtcsRequest.Roles roles = OtcsRequest.Roles.builder()
                .categories(item.getAttributes()).build();
        String fileName = StringUtils.isBlank(item.getDocumentTitle())?
                                            item.getFilename():item.getDocumentTitle();
        return OtcsRequest.builder()
                .type(OTCS_FILE_TYPE_144)
                .parent_id(parentId)
                .file(getFile(item.getSourceFilePath()))
                .name(fileName)
                .roles(roles).build();
    }

    private String getParentId(String srcPathInCSV, ScheduledMigrationJobsVO jobRequest) {
        Path folderPath = Paths.get(Paths.get(jobRequest.getSourcePath())
                .relativize(Paths.get(srcPathInCSV)).toString()).getParent();

        if(folderPath ==null){
            return String.valueOf(jobRequest.getOtcsObjectId());
        }
        if(!paths.containsKey(folderPath.toString())){
            log.info("Folder path does not contain in cache {}",folderPath);
            checkAndCreateDirectories(folderPath,jobRequest);
        }
        return paths.get(folderPath.toString());
    }

    private void checkAndCreateDirectories(Path folderPath, ScheduledMigrationJobsVO jobRequest) {
        AtomicReference<String> currentPath = new AtomicReference<>("");
        AtomicReference<String> parentId = new AtomicReference<>(String.valueOf(jobRequest.getOtcsObjectId()));
        folderPath.forEach(folderName -> {
            currentPath.set(String.valueOf(Paths.get(currentPath.get()).resolve(folderName)));  // Build the current path

            log.info("Current Path {}",Paths.get(currentPath.get()));
            // Check if the folder already exists in the map
            if (!paths.containsKey(currentPath.get()) &&
                    !checkIfDirectoryExists(folderName, parentId.toString(), currentPath.get())) {
                    createDirectory(folderName, parentId.toString(), currentPath.get());
                }
            parentId.set(paths.get(currentPath.toString()));
        });
    }

    private boolean checkIfDirectoryExists(Path folderName, String parentId, String currentPath) {
        log.info("Checking if directory already exists in id {} path {} folderName {}",parentId,currentPath,folderName);
        Map<String, Object> params = new HashMap<>();
        params.put(WHERE_TYPE, 0);
        OtcsDirResponse map = elvisClient.getAllNodes(parentId,params);
        Map<String,String> directoriesIdMap=getDirResponseData(map,currentPath);
        log.info("Adding to paths as directory already exists with id {} ",directoriesIdMap);
        paths.putAll(directoriesIdMap);
        return directoriesIdMap.containsKey(currentPath);
    }

    private void createDirectory(Path folderName, String parentId, String currentPath) {
        try {
            log.info("Creating Folder at parent ID {} path {}",parentId,currentPath);
            OtcsRequest req = OtcsRequest.builder()
                    .type(OTCS_FILE_TYPE_0)
                    .parent_id(parentId)
                    .name(folderName.toString()).build();
            OtcsResponse map = elvisClient.createDirectory(req);
            Data.Properties res = map.getResults().getData().getProperties();
            paths.put(currentPath, String.valueOf(res.getId()));

            log.info("Created Folder at {} path {} with Name {} = {}", parentId, currentPath, folderName,res.getId());
        } catch (DuplicateNodeException e) {
            //skips if same folder name already exists
            log.info("Duplicate Folder Found {} at otcs id {}",folderName,parentId);
        }catch (Exception e) {
            throw new OtcsServiceException("Failed Processing OpenTextService "+ e.getMessage());
        }
    }


    private static Map<String,String> getDirResponseData(OtcsDirResponse map, String currentPath) {
        Map<String,String> folders = new HashMap<>();
        for(Results result: map.getResults()){
            Data.Properties properties = result.getData().getProperties();
            Path parent =Paths.get(currentPath).getParent();
            Path path =(parent != null) ? parent: Paths.get("");
            path = path.resolve(properties.getName());
            folders.put(path.toString(), String.valueOf(properties.getId()));
        }
        return folders;
    }

    
}
