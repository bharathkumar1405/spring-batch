package com.iqvia.cmp.importtool.util;

public class DBConstants {
    public static final String OUT_RETURN_STATUS = "out_return_status";
    public static final String OUT_RETURN_CODE = "out_return_code";
    public static final String OUT_RETURN_MESSAGE = "out_return_message";

    public static final String FROM_INDEX = "fromIndex";
    public static final String TO_INDEX = "toIndex";
    public static final String IN_FROM_INDEX = "in_from_index";
    public static final String IN_TO_INDEX = "in_to_index";
    public static final String OUT_RETURN_TOTAL_RECORDS = "out_return_total_records";
    
    public static final String OUT_RETURN_SOURCE_CONNECTOR_TYPES = "out_return_source_connector_types";
    public static final String PROC_FETCH_SOURCE_CONNECTOR_TYPES = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_source_connector_types";

    public static final String IN_SOURCE_CONNECTOR_ID = "in_source_connector_id";
    public static final String IN_SOURCE_CONNECTOR_NAME = "in_source_connector_name";
    public static final String IN_SOURCE_CONNECTOR_TYPE_ID = "in_source_connector_type_id";
    public static final String IN_SOURCE_BASE_PATH_URL = "in_base_path_url";
    public static final String IN_SOURCE_SVC_ACCT_NAME = "in_svc_acct_name";
    public static final String IN_SOURCE_SVC_ACCT_PWD = "in_svc_acct_pwd";
    public static final String IN_MODIFIED_BY = "in_modified_by";
    public static final String PROC_UPDATE_SOURCE_CONNECTOR = "ELVIS_REF.IT_MIGRATION_PKG.proc_update_source_connector";

    public static final String PROC_DELETE_SOURCE_CONNECTOR = "ELVIS_REF.IT_MIGRATION_PKG.proc_delete_source_connector";
    
    public static final String OUT_RETURN_SOURCE_CONNECTORS_LIST = "out_return_src_connectors_list";
    public static final String PROC_FETCH_SOURCE_CONNECTORS = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_source_connectors";
    
    public static final String OUT_RETURN_DESTINATION_CONNECTOR_TYPES = "out_return_destination_connector_types";
    public static final String PROC_FETCH_DESTINATION_CONNECTOR_TYPES = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_destination_connector_types";

    public static final String IN_DEST_CONNECTOR_ID = "in_dest_connector_id";
    public static final String IN_DEST_CONNECTOR_NAME = "in_dest_connector_name";
    public static final String IN_DEST_CONNECTOR_TYPE_ID = "in_dest_connector_type_id";
    public static final String IN_BASE_PATH_URL = "in_base_path_url";
    public static final String IN_SVC_ACCT_NAME = "in_svc_acct_name";
    public static final String IN_SVC_ACCT_PWD = "in_svc_acct_pwd";
    public static final String PROC_UPDATE_DESTINATION_CONNECTOR = "ELVIS_REF.IT_MIGRATION_PKG.proc_update_destination_connector";
    
    public static final String PROC_DELETE_DESTINATION_CONNECTOR = "ELVIS_REF.IT_MIGRATION_PKG.proc_delete_destination_connector";

    public static final String OUT_RETURN_DEST_CONNECTOR_LIST = "out_return_dest_connectors_list";
    public static final String PROC_FETCH_DESTINATION_CONNECTORS = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_destination_connectors";

    public static final String OUT_RETURN_SOURCE_CONNECTORS = "out_return_source_connectors";
    public static final String OUT_RETURN_DEST_CONNECTORS = "out_return_dest_connectors";
    public static final String PROC_FETCH_SOURCE_DEST_CONNECTORS = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_source_dest_connectors";
    
    public static final String IN_MIGRATION_JOB_ID = "in_migration_job_id";
    public static final String IN_DESTINATION_CONNECTOR_ID = "in_destination_connector_id";
    public static final String IN_JOB_DESCRIPTION = "in_job_description";
    public static final String IN_CSV_FILE_MIGRATION_FLAG = "in_csv_file_migration";
    public static final String IN_SOURCE_PATH = "in_source_path";
    public static final String IN_ABSOLUTE_PAHT_IN_CSV = "in_absolute_path_in_csv";
    public static final String IN_CSV_LOCATION_PATH = "in_csv_location_path";
    public static final String IN_JSON_METADATA_MAPPING = "in_json_metadata_mapping";
    public static final String IN_OTCS_OBJECT_ID = "in_otcs_object_id";
    public static final String IN_SCHEDULED_DATE_TIME = "in_scheduled_date_time";
    public static final String IN_EXECUTION_DATE_TIME = "in_execution_date_time";
    public static final String IN_JOB_STATUS = "in_job_status";
    public static final String IN_CREATED_BY = "in_created_by";
    public static final String IN_RERUN_DATE_TIME = "in_rerun_date_time";
    public static final String IN_RERUN_BY = "in_rerun_by";
    public static final String OUT_RETURN_MIGRATION_JOB_ID = "out_return_migration_job_id";
    public static final String PROC_UPDATE_MIGRATION_JOB = "ELVIS_REF.IT_MIGRATION_PKG.proc_update_migration_job";
    
    public static final String PROC_DELETE_MIGRATION_JOB = "ELVIS_REF.IT_MIGRATION_PKG.proc_delete_migration_job";
    
    public static final String OUT_RETURN_JOB_AUTHENTICATION = "out_return_job_authentication";
    public static final String PROC_FETCH_MIGRATION_JOB_AUTHENTICATION = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_migration_job_authentication";

    public static final String OUT_RETURN_MIGRATION_JOB_DETAILS = "out_return_migration_job_details";
    public static final String PROC_FETCH_MIGRATION_JOB_DETAILS = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_migration_job_details";

    public static final String OUT_RETURN_SCHEDULED_MIGRATION_JOBS = "out_return_scheduled_migration_jobs";
    public static final String PROC_FETCH_SCHEDULED_MIGRATION_JOBS = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_scheduled_migration_jobs";
    
    public static final String PROC_UPDATE_MIGRATION_JOB_STATUS = "ELVIS_REF.IT_MIGRATION_PKG.proc_update_migration_job_status";
    
    public static final String IN_SCHEDULED_DATE = "in_scheduled_date";
    public static final String IN_JOB_START_TIME = "in_job_start_time";
    public static final String IN_JOB_END_TIME = "in_job_end_time";
    public static final String IN_JOB_DURATION = "in_job_duration";
    public static final String IN_TOTAL_COUNT = "in_total_count";
    public static final String IN_SUCCESS_COUNT = "in_success_count";
    public static final String IN_FAIL_COUNT = "in_fail_count";
    public static final String IN_DUPLICATE_COUNT = "in_duplicate_count";
    public static final String IN_CREATED_DATE = "in_created_date";
    public static final String PROC_CREATE_JOB_HISTORY_REPORT = "ELVIS_REF.IT_MIGRATION_PKG.proc_create_job_history_report";

    public static final String OUT_RETURN_JOB_HISTORY_REPORT = "out_return_job_history_report";
    public static final String PROC_FETCH_JOB_HISTORY_REPORT = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_job_history_report";
    
    public static final String IN_MIGRATION_VERSION_ID = "in_migration_version_id";
    public static final String IN_FILE_PATH = "in_file_path";
    public static final String IN_FILE_NAME = "in_file_name";
    public static final String IN_DOCUMENT_TITLE = "in_document_title";
    public static final String IN_OTCS_VERSION_ID = "in_otcs_version_id";
    public static final String IN_CATEGORY_ID = "in_category_id";
    public static final String IN_ATTRIBUTE_METADATA = "in_attribute_metadata";
    public static final String IN_FAILURE_REASON = "in_failure_reason";
    public static final String IN_JOB_RECONCILIATION_LIST = "in_job_reconciliation_list";
    public static final String PROC_CREATE_JOB_RECONCILIATION_RECORDS = "ELVIS_REF.IT_MIGRATION_PKG.proc_create_job_reconciliation_records";
    
    public static final String OUT_JOB_RECONCILIATION_RECORDS = "out_job_reconciliation_records";
    public static final String PROC_FETCH_JOB_RECONCILIATION_RECORDS = "ELVIS_REF.IT_MIGRATION_PKG.proc_fetch_job_reconciliation_records";
}
