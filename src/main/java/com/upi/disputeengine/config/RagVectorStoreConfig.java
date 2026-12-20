
package com.upi.disputeengine.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class RagVectorStoreConfig {

    @Bean(name = "rbiPolicyVectorStore")
    public VectorStore rbiPolicyVectorStore(
            @Qualifier("ragJdbcTemplate") JdbcTemplate ragJdbcTemplate,
            EmbeddingModel embeddingModel) {

        return PgVectorStore.builder(ragJdbcTemplate, embeddingModel)
                .initializeSchema(true)
                .vectorTableName("rbi_policy_vectors")
                .indexType(PgVectorStore.PgIndexType.NONE)
                .build();
    }
}
