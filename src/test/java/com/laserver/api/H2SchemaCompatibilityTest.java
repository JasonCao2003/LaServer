package com.laserver.api;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.sql.DriverManager;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class H2SchemaCompatibilityTest {

    @Test
    void schemaLoadsInH2MysqlMode() throws Exception {
        String url = "jdbc:h2:mem:laserver_schema_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1";
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource("schema-h2.sql"));
            assertDoesNotThrow(() -> populator.populate(conn));
            assertDoesNotThrow(() -> populator.populate(conn));
        }
    }
}
