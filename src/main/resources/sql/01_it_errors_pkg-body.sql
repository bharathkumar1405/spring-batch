CREATE OR REPLACE PACKAGE BODY IT_ERRORS_PKG AS

  PROCEDURE LOG_ERR (
            in_procedure_id VARCHAR2, 
            in_err_type VARCHAR2 DEFAULT 'APP', 
            in_short_err_msg VARCHAR2
  ) 
  IS
    PRAGMA AUTONOMOUS_TRANSACTION;
    p_sqlcode NUMBER;
	p_sqlerrm VARCHAR2(2000);
  
  BEGIN
	p_sqlcode :=SQLCODE;
    p_sqlerrm :=SQLERRM;
    
    INSERT INTO it_error_ref_data
                   (error_id,
                    source_procedure_id,
                    error_type,
                    error_code,
                    reliant_error_code,
                    short_description,
                    full_error_msg,
                    created_date,
                    updated_date,
					error_stack,
					error_backtrace,
					call_stack)
    VALUES
                   (IT_SEQ_ERROR_ID.NEXTVAL,
                    in_procedure_id,
                    NVL(in_err_type,'APP'),
                    p_sqlcode,
                    '',
                    in_short_err_msg,
                    p_sqlerrm,
                    sysdate,
                    '',
					dbms_utility.format_error_stack,
					dbms_utility.format_error_backtrace,
					dbms_utility.format_call_stack );
    COMMIT;
 
      EXCEPTION
       WHEN OTHERS THEN
            p_sqlcode :=SQLCODE;
            p_sqlerrm :=SQLERRM;
    
            INSERT INTO     it_error_ref_data
                           (error_id,
                            source_procedure_id,
                            error_type,
                            error_code,
                            reliant_error_code,
                            short_description,
                            full_error_msg,
                            created_date,
                            updated_date,
                            error_stack,
                            error_backtrace,
                            call_stack)
            VALUES
                           (IT_SEQ_ERROR_ID.NEXTVAL,
                            'ERRORS.LOG_ERR',
                            'APP',
                            p_sqlcode,
                            '',
                            'ERROR in ' || $$PLSQL_UNIT || ' at line ' || $$PLSQL_LINE,
                            p_sqlerrm,
                            sysdate,
                            '',
                            dbms_utility.format_error_stack,
                            dbms_utility.format_error_backtrace,
                            dbms_utility.format_call_stack );
    COMMIT;
    
  END LOG_ERR;

END IT_ERRORS_PKG;