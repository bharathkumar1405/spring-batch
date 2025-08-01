CREATE OR REPLACE PACKAGE IT_ERRORS_PKG AS 

  PROCEDURE LOG_ERR ( 
        in_procedure_id VARCHAR2, 
        in_err_type VARCHAR2 DEFAULT 'APP', 
        in_short_err_msg VARCHAR2
  );

END IT_ERRORS_PKG;