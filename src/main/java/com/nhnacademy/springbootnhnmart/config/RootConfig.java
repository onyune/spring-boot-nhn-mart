package com.nhnacademy.springbootnhnmart.config;


import java.time.Duration;
import javax.sql.DataSource;
import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class RootConfig {

    @Bean(name = "dataSource")
    public DataSource dataSource() {
        BasicDataSource dataSource = new BasicDataSource();

        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");

        dataSource.setUrl("jdbc:mySql://s4.java21.net:13306/nhn_academy_39");
        dataSource.setUsername("nhn_academy_39");
        dataSource.setPassword("6]fBj1QmPlpH2c");

        dataSource.setInitialSize(5);
        dataSource.setMaxTotal(5);
        dataSource.setMaxIdle(5);
        dataSource.setMinIdle(5);

        dataSource.setMaxWait(Duration.ofSeconds(2));
        dataSource.setValidationQuery("select 1");
        dataSource.setTestOnBorrow(true);
        dataSource.setTestOnReturn(true);
        return dataSource;
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource){
        return new DataSourceTransactionManager(dataSource);
    }
}
