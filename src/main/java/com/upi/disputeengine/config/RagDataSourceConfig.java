
package com.upi.disputeengine.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class RagDataSourceConfig {

    // Main database: transactions, bank records and disputes
    @Bean(name = "dataSource")
    @Primary
    public DataSource mainDataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.username}") String username,
            @Value("${spring.datasource.password}") String password) {

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName("org.postgresql.Driver");

        return dataSource;
    }

    // Separate database: RBI policy vectors
    @Bean(name = "ragDataSource")
    public DataSource ragDataSource(
            @Value("${rag.datasource.url}") String url,
            @Value("${rag.datasource.username}") String username,
            @Value("${rag.datasource.password}") String password) {

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName("org.postgresql.Driver");

        return dataSource;
    }

    @Bean(name = "ragJdbcTemplate")
    public JdbcTemplate ragJdbcTemplate(
            @Qualifier("ragDataSource") DataSource dataSource) {

        return new JdbcTemplate(dataSource);
    }
}
