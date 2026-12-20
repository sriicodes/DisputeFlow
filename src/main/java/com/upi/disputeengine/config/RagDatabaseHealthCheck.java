
package com.upi.disputeengine.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class RagDatabaseHealthCheck {

    @Bean
    public ApplicationRunner verifyRagDatabase(
            @Qualifier("ragJdbcTemplate") JdbcTemplate jdbcTemplate) {

        return args -> {
            String version = jdbcTemplate.queryForObject(
                    "SELECT version()",
                    String.class
            );

            String extension = jdbcTemplate.queryForObject(
                    "SELECT extversion FROM pg_extension WHERE extname = 'vector'",
                    String.class
            );

            System.out.println("RAG PostgreSQL connection successful!");
            System.out.println("Database version: " + version);
            System.out.println("pgvector version: " + extension);
        };
    }
}
