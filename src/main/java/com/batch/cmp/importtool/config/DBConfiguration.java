package com.iqvia.cmp.importtool.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class DBConfiguration {

    @Bean
    PlatformTransactionManager transactionManager(DataSource dataSource) {
        JpaTransactionManager jp= new JpaTransactionManager();
        jp.setDataSource(dataSource);
        return jp;
    }

    @Bean
    JdbcTemplate elvisJdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
