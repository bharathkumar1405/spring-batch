CREATE OR REPLACE
PACKAGE IT_MIGRATION_PKG 
AS 
    PROCEDURE proc_fetch_source_connector_types (
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_source_connector_types  OUT SYS_REFCURSOR
    );
    
    PROCEDURE proc_update_source_connector (
            in_source_connector_id      IN  NUMBER,
            in_source_connector_name    IN  VARCHAR2,
            in_source_connector_type_id IN  NUMBER,
            in_base_path_url            IN  VARCHAR2,
            in_svc_acct_name            IN  VARCHAR2,
            in_svc_acct_pwd             IN  VARCHAR2,
            in_modified_by              IN  VARCHAR2,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    );
    
    PROCEDURE proc_delete_source_connector (
            in_source_connector_id      IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    );
    
    PROCEDURE proc_fetch_source_connectors (
            in_from_index               IN  NUMBER,
            in_to_index                 IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_total_records    OUT NUMBER,
            out_return_src_connectors_list   OUT SYS_REFCURSOR
    );
    
    PROCEDURE proc_fetch_destination_connector_types (
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_destination_connector_types  OUT SYS_REFCURSOR
    );

    PROCEDURE proc_update_destination_connector (
            in_dest_connector_id            IN  NUMBER,
            in_dest_connector_name          IN  VARCHAR2,
            in_dest_connector_type_id       IN  NUMBER,
            in_base_path_url                IN  VARCHAR2,
            in_svc_acct_name                IN  VARCHAR2,
            in_svc_acct_pwd                 IN  VARCHAR2,
            in_modified_by                  IN  VARCHAR2,
            out_return_status               OUT VARCHAR2,
            out_return_code                 OUT VARCHAR2,
            out_return_message              OUT VARCHAR2
    );
    
    PROCEDURE proc_delete_destination_connector (
            in_dest_connector_id        IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    );
    
    PROCEDURE proc_fetch_destination_connectors (
            in_from_index                   IN  NUMBER,
            in_to_index                     IN  NUMBER,
            out_return_status               OUT VARCHAR2,
            out_return_code                 OUT VARCHAR2,
            out_return_message              OUT VARCHAR2,
            out_return_total_records        OUT NUMBER,
            out_return_dest_connectors_list OUT SYS_REFCURSOR
    );
    
    PROCEDURE proc_fetch_source_dest_connectors (
            out_return_status               OUT VARCHAR2,
            out_return_code                 OUT VARCHAR2,
            out_return_message              OUT VARCHAR2,
            out_return_source_connectors    OUT SYS_REFCURSOR,
            out_return_dest_connectors      OUT SYS_REFCURSOR
    );
    
    PROCEDURE proc_update_migration_job (
            in_migration_job_id         IN  NUMBER,
            in_source_connector_id      IN  NUMBER,
            in_destination_connector_id IN  NUMBER,
            in_job_description          IN  VARCHAR2,
            in_otcs_object_id           IN  NUMBER,
            in_csv_file_migration       IN  VARCHAR2,
            in_source_path              IN  VARCHAR2,
            in_absolute_path_in_csv     IN  VARCHAR2,
            in_csv_location_path        IN  VARCHAR2,
            in_json_metadata_mapping    IN  CLOB,
            in_scheduled_date_time      IN  TIMESTAMP,
            in_job_status               IN  VARCHAR2,
            in_modified_by              IN  VARCHAR2,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_migration_job_id OUT NUMBER
    );
    
    PROCEDURE proc_delete_migration_job (
            in_migration_job_id         IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    );
    
    PROCEDURE proc_fetch_migration_job_authentication (
            in_source_connector_id      IN  NUMBER,
            in_destination_connector_id IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_job_authenticaiton      OUT SYS_REFCURSOR
    );
    
    PROCEDURE proc_fetch_migration_job_details (
            in_migration_job_id         IN  NUMBER, 
            in_job_status               IN  VARCHAR2,
            in_from_index               IN  NUMBER,
            in_to_index                 IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_total_records    OUT NUMBER,
            out_return_migration_job_details      OUT SYS_REFCURSOR
    );
    
    PROCEDURE proc_fetch_scheduled_migration_jobs (
            in_migration_job_id         IN  NUMBER, 
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_scheduled_migration_jobs      OUT SYS_REFCURSOR
    );
    
    PROCEDURE proc_update_migration_job_status (
            in_migration_job_id         IN  NUMBER,
--            in_job_description          IN  VARCHAR2,
            in_execution_date_time      IN  TIMESTAMP,
            in_job_status               IN  VARCHAR2,
            in_modified_by              IN  VARCHAR2,
--            in_rerun_date_time          IN  TIMESTAMP,
--            in_rerun_by                 IN  VARCHAR2,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    );
    
    PROCEDURE proc_create_job_history_report (
            in_migration_job_id         IN  NUMBER,
            in_job_description          IN  VARCHAR2,
            in_scheduled_date           IN  TIMESTAMP,
            in_job_status               IN  VARCHAR2,
            in_job_start_time           IN  TIMESTAMP,          
            in_job_end_time             IN  TIMESTAMP,
            in_job_duration             IN  VARCHAR2,
            in_total_count              IN  NUMBER,
            in_success_count            IN  NUMBER,
            in_fail_count               IN  NUMBER,
            in_duplicate_count          IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    );
    
    PROCEDURE proc_fetch_job_history_report (
            in_migration_job_id         IN  NUMBER,
            in_from_index               IN  NUMBER,
            in_to_index                 IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_total_records    OUT NUMBER,
            out_return_job_history_report  OUT SYS_REFCURSOR
    );
    
    PROCEDURE proc_create_job_reconciliation_records (
            in_migration_job_id         IN  NUMBER,
            in_migration_version_id     IN  NUMBER,
            in_file_path                IN  VARCHAR2,
            in_file_name                IN  VARCHAR2,
            in_document_title           IN  VARCHAR2,       
            in_otcs_version_id          IN  NUMBER,       
            in_otcs_object_id           IN  NUMBER,
            in_category_id              IN  NUMBER,
            in_attribute_metadata       IN  VARCHAR2,
            in_failure_reason           IN  VARCHAR2,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    );
    
    PROCEDURE proc_fetch_job_reconciliation_records (
            in_migration_job_id         IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_job_history_report  OUT SYS_REFCURSOR
    );

END IT_MIGRATION_PKG;