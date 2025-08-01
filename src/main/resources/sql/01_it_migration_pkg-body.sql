CREATE OR REPLACE
PACKAGE BODY IT_MIGRATION_PKG AS

    PROCEDURE proc_fetch_source_connector_types (
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_source_connector_types  OUT SYS_REFCURSOR
    )  
    IS
        sp_name         VARCHAR2(200) := 'proc_fetch_source_connector_types';
        sp_err_location  VARCHAR2(500);
    BEGIN
        out_return_status := 'SUCCESS';
        
        OPEN out_return_source_connector_types FOR
            SELECT sct.connector_type_id, sct.connector_type
              FROM it_source_connector_type sct;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
      END proc_fetch_source_connector_types;
      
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
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_update_source_connector';
        sp_err_location     VARCHAR2(500);
        v_connector_id      NUMBER;
        v_migration_job_id  NUMBER;
        
    BEGIN
        out_return_status := 'SUCCESS';
        
        BEGIN
            SELECT connector_id INTO v_connector_id
              FROM it_source_connector
             WHERE UPPER(connector_name) = UPPER(in_source_connector_name)
               AND connector_type_id = in_source_connector_type_id
               AND connector_id != in_source_connector_id;
        EXCEPTION
            WHEN OTHERS THEN
            v_connector_id := NULL;
        END;
            
        IF v_connector_id IS NOT NULL THEN
            out_return_status := 'FAILED';
            out_return_message := 'Duplicate Found for Selected Connector Type. Please revise Connector Name';
        ELSE
            IF in_source_connector_id IS NOT NULL THEN
                BEGIN
                    SELECT migration_job_id INTO v_migration_job_id FROM it_migration_job WHERE source_connector_id = in_source_connector_id;
                    EXCEPTION
                        WHEN OTHERS THEN
                        v_migration_job_id := NULL;
                END;
                IF v_migration_job_id IS NOT NULL THEN
                    out_return_status := 'FAILED';
                    out_return_message := 'Migration Job already exists for this source connector';
                ELSE
                    UPDATE it_source_connector
                       SET connector_name = in_source_connector_name, 
                           connector_type_id = in_source_connector_type_id,
                           modified_by = in_modified_by
                     WHERE connector_id = in_source_connector_id;
                END IF;
            ELSE
                INSERT INTO it_source_connector (connector_id, connector_name, connector_type_id, 
                       base_path_url, svc_acct_name, svc_acct_pwd, created_by)
                VALUES (it_seq_source_connector_id.nextval, in_source_connector_name, in_source_connector_type_id, 
                       in_base_path_url, in_svc_acct_name, in_svc_acct_pwd, in_modified_by);
                
            END IF;
            COMMIT;
        END IF;
        
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_update_source_connector;
    
    PROCEDURE proc_delete_source_connector (
            in_source_connector_id      IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_delete_source_connector';
        sp_err_location     VARCHAR2(500);
        v_source_connectors NUMBER;
    BEGIN
        out_return_status := 'SUCCESS';
        
        SELECT COUNT(DISTINCT source_connector_id) INTO v_source_connectors
          FROM it_migration_job
         WHERE source_connector_id = in_source_connector_id;
            
        IF v_source_connectors > 0 THEN
            out_return_status := 'FAILED';
            out_return_message := 'Souce Connector can not be deleted as it is associated with Migration Job';
        ELSE
            DELETE FROM it_source_connector WHERE connector_id = in_source_connector_id;
        END IF;
        COMMIT;
        
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_delete_source_connector;
      
    PROCEDURE proc_fetch_source_connectors (
            in_from_index               IN  NUMBER,
            in_to_index                 IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_total_records    OUT NUMBER,
            out_return_src_connectors_list   OUT SYS_REFCURSOR
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_fetch_source_connectors';
        sp_err_location     VARCHAR2(500);
        v_connector_id      NUMBER;
        v_migration_job_id  NUMBER;
        
    BEGIN
        out_return_status := 'SUCCESS';
        
        SELECT COUNT(*) INTO out_return_total_records FROM it_source_connector;
        
        OPEN out_return_src_connectors_list FOR
             SELECT sc.connector_id as source_connector_id, sc.connector_name as source_connector_name, 
                    sct.connector_type_id as source_connector_type_id, sct.connector_type as source_connector_type, 
                    sc.base_path_url as source_base_path_url, sc.svc_acct_name as source_user_name, sc.svc_acct_pwd as source_password,
                    sc.created_date, sc.modified_date
               FROM it_source_connector sc,
                    it_source_connector_type sct
              WHERE sc.connector_type_id = sct.connector_type_id
                AND sc.connector_id IN ( 
                        SELECT connector_id
                          FROM (SELECT connector_id, row_number() over (ORDER BY created_date desc) line_number FROM it_source_connector)
                         WHERE line_number BETWEEN in_from_index AND in_to_index)
              ORDER BY sc.created_date DESC;
        
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_source_connectors;
      
    PROCEDURE proc_fetch_destination_connector_types (
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_destination_connector_types  OUT SYS_REFCURSOR
    )  
    IS
        sp_name         VARCHAR2(200) := 'proc_fetch_destination_connector_types';
        sp_err_location  VARCHAR2(500);
    BEGIN
        out_return_status := 'SUCCESS';
        
        OPEN out_return_destination_connector_types FOR
            SELECT dct.connector_type_id, dct.connector_type
              FROM it_destination_connector_type dct;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_destination_connector_types;
  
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
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_update_destination_connector';
        sp_err_location     VARCHAR2(500);
        v_connector_id      NUMBER;
        v_migration_job_id  NUMBER;
    BEGIN
        out_return_status := 'SUCCESS';
        
        BEGIN
            SELECT connector_id INTO v_connector_id
              FROM it_destination_connector
             WHERE UPPER(connector_name) = UPPER(in_dest_connector_name)
               AND connector_type_id = in_dest_connector_type_id
               AND connector_id != in_dest_connector_id;
        EXCEPTION
            WHEN OTHERS THEN
            v_connector_id := NULL;
        END;
            
        IF v_connector_id IS NOT NULL THEN
            out_return_status := 'FAILED';
            out_return_message := 'Duplicate Found for Selected Connector Type. Please revise Connector Name';
        ELSE
            IF in_dest_connector_id IS NOT NULL THEN
                BEGIN
                    SELECT migration_job_id INTO v_migration_job_id FROM it_migration_job WHERE destination_connector_id = in_dest_connector_id;
                    EXCEPTION
                        WHEN OTHERS THEN
                        v_migration_job_id := NULL;
                END;
                IF v_migration_job_id IS NOT NULL THEN
                    out_return_status := 'FAILED';
                    out_return_message := 'Migration Job already exists for this destination connector';
                ELSE
                    UPDATE it_destination_connector
                       SET connector_name = in_dest_connector_name, 
                           connector_type_id = in_dest_connector_type_id,
                           base_path_url = in_base_path_url,
                           svc_acct_name = in_svc_acct_name,
                           svc_acct_pwd = in_svc_acct_pwd,
                           modified_by = in_modified_by
                     WHERE connector_id = in_dest_connector_id;
                END IF;
            ELSE
                INSERT INTO it_destination_connector (connector_id, connector_name, connector_type_id, 
                        base_path_url, svc_acct_name, svc_acct_pwd, created_by)
                VALUES (it_seq_destination_connector_id.nextval, in_dest_connector_name, in_dest_connector_type_id, 
                        in_base_path_url, in_svc_acct_name, in_svc_acct_pwd, in_modified_by);
                
            END IF;
            COMMIT;
        END IF;
        
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_update_destination_connector;
    
    PROCEDURE proc_delete_destination_connector (
            in_dest_connector_id        IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_delete_destination_connector';
        sp_err_location     VARCHAR2(500);
        v_dest_connectors NUMBER;
    BEGIN
        out_return_status := 'SUCCESS';
        
        SELECT COUNT(DISTINCT destination_connector_id) INTO v_dest_connectors
          FROM it_migration_job
         WHERE destination_connector_id = in_dest_connector_id;
            
        IF v_dest_connectors > 0 THEN
            out_return_status := 'FAILED';
            out_return_message := 'Destination Connector can not be deleted as it is associated with Migration Job';
        ELSE
            DELETE FROM it_destination_connector WHERE connector_id = in_dest_connector_id;
        END IF;
        COMMIT;
        
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_delete_destination_connector;
  
    PROCEDURE proc_fetch_destination_connectors (
            in_from_index                   IN  NUMBER,
            in_to_index                     IN  NUMBER,
            out_return_status               OUT VARCHAR2,
            out_return_code                 OUT VARCHAR2,
            out_return_message              OUT VARCHAR2,
            out_return_total_records        OUT NUMBER,
            out_return_dest_connectors_list OUT SYS_REFCURSOR
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_fetch_destination_connectors';
        sp_err_location     VARCHAR2(500);
        v_connector_id      NUMBER;
        v_migration_job_id  NUMBER;
    BEGIN
        out_return_status := 'SUCCESS';
        
        SELECT COUNT(*) INTO out_return_total_records FROM it_destination_connector;
                
        OPEN out_return_dest_connectors_list FOR
             SELECT dc.connector_id as dest_connector_id, dc.connector_name as dest_connector_name, 
                    dct.connector_type_id as dest_connector_type_id, dct.connector_type as dest_connector_type, 
                    dc.base_path_url as dest_base_path_url, dc.svc_acct_name as dest_user_name, dc.svc_acct_pwd as dest_password, 
                    dc.created_date, dc.modified_date
               FROM it_destination_connector dc,
                    it_destination_connector_type dct
              WHERE dc.connector_type_id = dct.connector_type_id
                AND dc.connector_id IN ( 
                        SELECT connector_id
                          FROM (SELECT connector_id, row_number() over (ORDER BY created_date desc) line_number FROM it_destination_connector)
                         WHERE line_number BETWEEN in_from_index AND in_to_index)
              ORDER BY dc.created_date DESC;
        
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_destination_connectors;
    
    PROCEDURE proc_fetch_source_dest_connectors (
            out_return_status               OUT VARCHAR2,
            out_return_code                 OUT VARCHAR2,
            out_return_message              OUT VARCHAR2,
            out_return_source_connectors    OUT SYS_REFCURSOR,
            out_return_dest_connectors      OUT SYS_REFCURSOR
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_fetch_source_dest_connectors';
        sp_err_location     VARCHAR2(500);
        v_connector_id      NUMBER;
        v_migration_job_id  NUMBER;
    BEGIN
        out_return_status := 'SUCCESS';
                
        OPEN out_return_source_connectors FOR
             SELECT sc.connector_id as source_connector_id, sc.connector_name as source_connector_name
               FROM it_source_connector sc
              ORDER BY sc.created_date DESC;
        
        OPEN out_return_dest_connectors FOR
             SELECT dc.connector_id as dest_connector_id, dc.connector_name as dest_connector_name
               FROM it_destination_connector dc
              ORDER BY dc.created_date DESC;
        
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_source_dest_connectors;
    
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
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_update_migration_job';
        sp_err_location     VARCHAR2(500);
        v_migration_job_id  NUMBER;
    BEGIN
        out_return_status := 'SUCCESS';
        
        BEGIN
            SELECT migration_job_id INTO v_migration_job_id
              FROM it_migration_job
             WHERE UPPER(job_description) = UPPER(in_job_description)
               AND source_connector_id = in_source_connector_id
               AND destination_connector_id = in_destination_connector_id
               AND migration_job_id != in_migration_job_id;
        EXCEPTION
            WHEN OTHERS THEN
            v_migration_job_id := NULL;
        END;
            
        IF v_migration_job_id IS NOT NULL THEN
            out_return_status := 'FAILED';
            out_return_message := 'Duplicate Found for Selected source and destination Connectors. Please revise';
        ELSE
            IF in_migration_job_id IS NOT NULL THEN
                UPDATE it_migration_job
                   SET job_description = in_job_description, 
                       source_connector_id = in_source_connector_id,
                       destination_connector_id = in_destination_connector_id,
--                       scheduled_date_time = in_scheduled_date_time,
                       otcs_object_id = in_otcs_object_id,
                       csv_file_migration = in_csv_file_migration,
                       source_path = in_source_path,
                       csv_location_path = in_csv_location_path,
                       json_metadata_mapping = in_json_metadata_mapping,
                       modified_by = in_modified_by
                 WHERE migration_job_id = in_migration_job_id;
                 
                 out_return_migration_job_id := in_migration_job_id;
                 
            ELSE
                INSERT INTO it_migration_job (migration_job_id, source_connector_id, destination_connector_id, job_description, 
                       otcs_object_id, csv_file_migration, source_path, absolute_path_in_csv, csv_location_path, json_metadata_mapping, scheduled_date_time, 
                       job_status, created_by)
                VALUES (IT_SEQ_MIGRATION_JOB_ID.NEXTVAL, in_source_connector_id, in_destination_connector_id, in_job_description, 
                       in_otcs_object_id, in_csv_file_migration, in_source_path, in_absolute_path_in_csv, in_csv_location_path, in_json_metadata_mapping, in_scheduled_date_time, 
                       in_job_status, in_modified_by)
             RETURNING migration_job_id INTO out_return_migration_job_id;
                
            END IF;
            COMMIT;
        END IF;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_update_migration_job;
    
    PROCEDURE proc_delete_migration_job (
            in_migration_job_id         IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2
    )  
    IS
        sp_name             VARCHAR2(200) := 'proc_delete_migration_job';
        sp_err_location     VARCHAR2(500);
        v_migration_job_id  NUMBER;
    BEGIN
        out_return_status := 'SUCCESS';
        
        BEGIN
            SELECT migration_job_id INTO v_migration_job_id
              FROM it_migration_job
             WHERE UPPER(job_status) = 'SCHEDULED'
               AND SYSTIMESTAMP AT TIME ZONE 'UTC' < (scheduled_date_time AT TIME ZONE 'UTC' - INTERVAL '5' MINUTE)
               AND migration_job_id = in_migration_job_id;
               
        EXCEPTION
            WHEN OTHERS THEN
            v_migration_job_id := NULL;
        END;
            
        IF v_migration_job_id IS NOT NULL THEN
            DELETE FROM it_migration_job WHERE migration_job_id = in_migration_job_id;
        ELSE
            out_return_status := 'FAILED';
            out_return_message := 'Scheduled job can not be deleted as it is in Running state or about to start in 5 minutes';
        END IF;
        COMMIT;
        
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_delete_migration_job;
    
    PROCEDURE proc_fetch_migration_job_authentication (
            in_source_connector_id      IN  NUMBER,
            in_destination_connector_id IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_job_authenticaiton      OUT SYS_REFCURSOR
    )  
    IS
        sp_name         VARCHAR2(200) := 'proc_fetch_migration_job_authentication';
        sp_err_location  VARCHAR2(500);
    BEGIN
        out_return_status := 'SUCCESS';
        
        OPEN out_return_job_authenticaiton FOR
            SELECT sc.connector_name as source_connector_name, sct.connector_type as source_connector_type, 
                   sc.base_path_url as source_base_path, sc.svc_acct_name as source_user_name, sc.svc_acct_pwd as source_password,
                   dc.connector_name as destination_connector_name, dct.connector_type as destination_connector_type, 
                   dc.base_path_url as destination_base_path, dc.svc_acct_name as destination_user_name, dc.svc_acct_pwd as destination_password
              FROM it_source_connector sc,
                   it_source_connector_type sct,
                   it_destination_connector dc,
                   it_destination_connector_type dct
             WHERE sc.connector_id = in_source_connector_id
               AND dc.connector_id = in_destination_connector_id
               AND sct.connector_type_id = sc.connector_type_id
               AND dct.connector_type_id = dc.connector_type_id;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_migration_job_authentication;
    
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
    )  
    IS
        sp_name         VARCHAR2(200) := 'proc_fetch_migration_job_details';
        sp_err_location VARCHAR2(500);
        migration_query VARCHAR2(4000);
    BEGIN
        out_return_status := 'SUCCESS';
        
        SELECT COUNT(*) INTO out_return_total_records FROM it_migration_job;
        
        migration_query := 
           'SELECT mj.migration_job_id, mj.job_description, sc.connector_id as source_connector_id, sc.connector_name as source_connector_name, 
                   dc.connector_id as dest_connector_id, dc.connector_name as destination_connector_name,
                   mj.source_path, mj.absolute_path_in_csv, mj.csv_location_path, mj.otcs_object_id,mj.csv_file_migration,
                   mj.json_metadata_mapping as json_metadata_mapping,
                   mj.scheduled_date_time, mj.execution_date_time, mj.job_status, mj.created_date, mj.created_by, mj.rerun_date_time, 
                   mj.rerun_by, mj.modified_date, mj.modified_by
              FROM it_migration_job mj,
                   it_source_connector sc,
                   it_destination_connector dc
             WHERE ';
        IF in_migration_job_id IS NULL THEN
            IF in_job_status IS NULL OR UPPER(in_job_status) = 'NULL' THEN
                 migration_query := migration_query ||
                           'mj.source_connector_id = sc.connector_id
                       AND mj.destination_connector_id = dc.connector_id
                       AND mj.migration_job_id IN ( 
                            SELECT migration_job_id
                              FROM (SELECT migration_job_id, row_number() over (ORDER BY created_date desc) line_number FROM it_migration_job )
                             WHERE line_number BETWEEN ' || in_from_index || ' AND ' || in_to_index || ')
                     ORDER BY created_date desc';
            ELSE
                migration_query := migration_query ||
                           'mj.source_connector_id = sc.connector_id
                       AND mj.destination_connector_id = dc.connector_id
                       AND mj.migration_job_id IN ( 
                            SELECT migration_job_id
                              FROM (SELECT migration_job_id, row_number() over (ORDER BY created_date desc) line_number 
                                    FROM it_migration_job WHERE UPPER(job_status) = UPPER(''' || in_job_status || ''') )
                             WHERE line_number BETWEEN ' || in_from_index || ' AND ' || in_to_index || ')
                     ORDER BY created_date desc';
            END IF;
        ELSE
            migration_query := migration_query ||
                   'mj.migration_job_id = ' || in_migration_job_id || 
             ' AND mj.source_connector_id = sc.connector_id
               AND mj.destination_connector_id = dc.connector_id
             ORDER BY mj.created_date DESC';
        END IF;
             
        OPEN out_return_migration_job_details FOR migration_query;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_migration_job_details;
    
    PROCEDURE proc_fetch_scheduled_migration_jobs (
            in_migration_job_id         IN  NUMBER, 
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_scheduled_migration_jobs      OUT SYS_REFCURSOR
    )  
    IS
        sp_name         VARCHAR2(200) := 'proc_fetch_scheduled_migration_jobs';
        sp_err_location  VARCHAR2(500);
    BEGIN
        out_return_status := 'SUCCESS';
        
        OPEN out_return_scheduled_migration_jobs FOR
            SELECT mj.migration_job_id, mj.job_description, 
                   sc.connector_name as source_connector_name, sc.base_path_url as source_base_path_url, sc.svc_acct_name as source_user_name, sc.svc_acct_pwd as source_password,
                   dc.connector_name as dest_connector_name, dc.base_path_url as dest_base_path_url, dc.svc_acct_name as dest_user_name, dc.svc_acct_pwd as dest_password,
                   mj.otcs_object_id, mj.csv_file_migration, mj.source_path, mj.absolute_path_in_csv, mj.csv_location_path,
                   mj.json_metadata_mapping as json_metadata_mapping
              FROM it_migration_job mj,
                   it_source_connector sc,
                   it_destination_connector dc
             WHERE mj.source_connector_id = sc.connector_id
               AND mj.destination_connector_id = dc.connector_id
               AND (
                    (mj.migration_job_id IS NOT NULL AND mj.migration_job_id = in_migration_job_id)
                    OR 
                    (mj.migration_job_id IS NULL AND 
                    mj.scheduled_date_time AT TIME ZONE 'UTC' BETWEEN SYSTIMESTAMP AT TIME ZONE 'UTC' AND SYSTIMESTAMP AT TIME ZONE 'UTC' + INTERVAL '30' MINUTE)
                   )
             ORDER BY mj.scheduled_date_time DESC;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_scheduled_migration_jobs;
    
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
    )
    IS
        sp_name             VARCHAR2(200) := 'proc_update_migration_job_status';
        sp_err_location     VARCHAR2(500);
        v_migration_job_id  NUMBER;
    BEGIN
        out_return_status := 'SUCCESS';
        
        UPDATE it_migration_job
           SET execution_date_time = in_execution_date_time, 
               job_status = in_job_status,
               modified_by = in_modified_by
--               rerun_date_time = in_rerun_date_time,
--               rerun_by = in_rerun_by
         WHERE migration_job_id = in_migration_job_id;
--           AND job_description = in_job_description;
        COMMIT;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_update_migration_job_status;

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
    )  
    IS
        sp_name                 VARCHAR2(200) := 'proc_create_job_history_report';
        sp_err_location         VARCHAR2(500);
        v_migration_job_id   NUMBER;
        
    BEGIN
        out_return_status := 'SUCCESS';

        BEGIN
            SELECT DISTINCT migration_job_id INTO v_migration_job_id 
              FROM it_migration_job WHERE migration_job_id = in_migration_job_id;
            EXCEPTION
                WHEN OTHERS THEN
                    v_migration_job_id := NULL;
        END;
        
        IF v_migration_job_id IS NOT NULL THEN
            INSERT INTO it_job_history_report
                   (job_history_report_id, migration_job_id, job_status, job_start_time, 
                   job_end_time, job_duration, total_count, success_count, fail_count, duplicate_count)
            VALUES (IT_SEQ_JOB_HISTORY_REPORT_ID.NEXTVAL, in_migration_job_id, in_job_status, 
                   in_job_start_time, in_job_end_time, in_job_duration, in_total_count, in_success_count, 
                   in_fail_count, in_duplicate_count);
        ELSE
            out_return_status := 'FAILED';
            out_return_message := 'Migration Job Id : ' || in_migration_job_id || ' does not exists';
        END IF;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_create_job_history_report;
    
    PROCEDURE proc_fetch_job_history_report (
            in_migration_job_id         IN  NUMBER,
            in_from_index               IN  NUMBER,
            in_to_index                 IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_total_records    OUT NUMBER,
            out_return_job_history_report  OUT SYS_REFCURSOR
    )  
    IS
        sp_name         VARCHAR2(200) := 'proc_fetch_job_history_report';
        sp_err_location  VARCHAR2(500);
    BEGIN
        out_return_status := 'SUCCESS';
        
        SELECT COUNT(*) INTO out_return_total_records FROM it_job_history_report WHERE migration_job_id = in_migration_job_id;
        
        OPEN out_return_job_history_report FOR
            SELECT jhr.job_history_report_id, jhr.migration_job_id, sj.job_description,
                   sc.connector_name as source_connector_name, dc.connector_name as destination_connector_name,
                   jhr.job_status, jhr.job_start_time, jhr.job_end_time, jhr.job_duration, jhr.total_count, 
                   jhr.success_count, jhr.fail_count, jhr.duplicate_count, jhr.created_date
              FROM it_job_history_report jhr,
                   it_source_connector sc,
                   it_destination_connector dc,
                   it_migration_job sj
             WHERE jhr.migration_job_id = in_migration_job_id
               AND sj.migration_job_id = jhr.migration_job_id
               AND sc.connector_id = sj.source_connector_id
               AND dc.connector_id = sj.destination_connector_id
               AND jhr.job_history_report_id IN ( 
                            SELECT job_history_report_id
                              FROM (SELECT job_history_report_id, row_number() over (ORDER BY created_date desc) line_number 
                                    FROM it_job_history_report WHERE migration_job_id = in_migration_job_id)
                             WHERE line_number BETWEEN in_from_index AND in_to_index)
             ORDER BY jhr.created_date desc;

             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_job_history_report;
    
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
    )  
    IS
        sp_name                 VARCHAR2(200) := 'proc_create_job_reconciliation_records';
        sp_err_location         VARCHAR2(500);
        v_migration_job_id   NUMBER;
        
    BEGIN
        out_return_status := 'SUCCESS';

        BEGIN
            SELECT DISTINCT migration_job_id INTO v_migration_job_id 
              FROM it_migration_job WHERE migration_job_id = in_migration_job_id;
            EXCEPTION
                WHEN OTHERS THEN
                    v_migration_job_id := NULL;
        END;
        
        IF v_migration_job_id IS NOT NULL THEN
            INSERT INTO it_job_reconciliation_report
                   (job_reconciliation_id, migration_job_id, migration_version_id, file_path, 
                   file_name, document_title, otcs_object_id, otcs_version_id, category_id,
                   attribute_metadata, failure_reason)
            VALUES (IT_SEQ_JOB_RECONCILIATION_ID.NEXTVAL, in_migration_job_id, in_migration_version_id, in_file_path,
                   in_file_name, in_document_title, in_otcs_version_id, in_otcs_object_id, in_category_id,
                   in_attribute_metadata, in_failure_reason);
        ELSE
            out_return_status := 'FAILED';
            out_return_message := 'Migration Job Id : ' || in_migration_job_id || ' does not exists';
        END IF;
             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_create_job_reconciliation_records;
    
    PROCEDURE proc_fetch_job_reconciliation_records (
            in_migration_job_id         IN  NUMBER,
            out_return_status           OUT VARCHAR2,
            out_return_code             OUT VARCHAR2,
            out_return_message          OUT VARCHAR2,
            out_return_job_history_report  OUT SYS_REFCURSOR
    )
    IS
        sp_name         VARCHAR2(200) := 'proc_fetch_job_reconciliation_records';
        sp_err_location  VARCHAR2(500);
    BEGIN
        out_return_status := 'SUCCESS';
        
        OPEN out_return_job_history_report FOR
            SELECT jrr.job_reconciliation_id, jrr.migration_job_id, jrr.migration_version_id, jrr.file_path, 
                   jrr.file_name, jrr.document_title, jrr.otcs_object_id, jrr.otcs_version_id, jrr.category_id,
                   jrr.attribute_metadata, jrr.failure_reason
              FROM it_job_reconciliation_report jrr
             WHERE jrr.migration_job_id = in_migration_job_id;

             
    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;

            out_return_status := 'FAILURE';
            IF $$plsql_unit IS NOT NULL THEN
                sp_err_location := 'ERROR in '
                                  || $$plsql_unit
                                  || ' at line '
                                  || $$plsql_line;
            ELSE
                sp_err_location := 'ERROR in ' || sp_name;
            END IF;
            out_return_code := sqlcode;
            out_return_message := sp_err_location
                                    || ' -> '
                                    || sqlerrm;
            it_errors_pkg.log_err(sp_name, 'APP', sp_err_location);
 
    END proc_fetch_job_reconciliation_records;
    
END IT_MIGRATION_PKG;