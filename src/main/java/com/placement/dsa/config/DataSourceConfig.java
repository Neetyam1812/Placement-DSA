package com.placement.dsa.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.orm.jpa.EntityManagerFactoryDependsOnPostProcessor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

/**
 * Ensures the target PostgreSQL schema exists before JPA/Hibernate initializes
 * and logs active database metadata once startup completes.
 * Intentionally does NOT suppress real database connection or permission errors,
 * and skips non-PostgreSQL datasources such as test H2 or MySQL.
 */
@Configuration
public class DataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(DataSourceConfig.class);

    private final DataSource dataSource;

    public DataSourceConfig(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Bean
    public static EntityManagerFactoryDependsOnPostProcessor entityManagerFactoryDependsOnSchemaInitializer() {
        return new EntityManagerFactoryDependsOnPostProcessor("databaseSchemaInitializer");
    }

    @Bean(name = "databaseSchemaInitializer")
    public InitializingBean databaseSchemaInitializer(Environment environment) {
        return () -> initializePostgreSqlSchema(this.dataSource, environment);
    }

    /**
     * Creates the configured PostgreSQL schema with CREATE SCHEMA IF NOT EXISTS before Hibernate runs ddl-auto.
     */
    public static void initializePostgreSqlSchema(DataSource dataSource, Environment environment) throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            String productName = meta.getDatabaseProductName();
            String url = meta.getURL();
            if (productName == null || !productName.toLowerCase(Locale.ROOT).contains("postgresql")
                    || (url != null && url.startsWith("jdbc:h2:"))) {
                return;
            }

            String schema = resolveConfiguredSchema(environment, url);
            boolean exists = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM information_schema.schemata WHERE schema_name = ?")) {
                ps.setString(1, schema);
                try (ResultSet rs = ps.executeQuery()) {
                    exists = rs.next();
                }
            }

            if (!exists) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("CREATE SCHEMA IF NOT EXISTS \"" + schema + "\"");
                }
                if (!conn.getAutoCommit()) {
                    conn.commit();
                }
                log.info("Created missing PostgreSQL schema '{}'.", schema);
            } else {
                log.debug("PostgreSQL schema '{}' already exists.", schema);
            }
        }
    }

    static String resolveConfiguredSchema(Environment environment, String jdbcUrl) {
        String candidate = null;
        if (environment != null) {
            candidate = trimToNull(environment.getProperty("app.db.schema"));
            if (candidate == null) {
                candidate = trimToNull(environment.getProperty("spring.jpa.properties.hibernate.default_schema"));
            }
            if (candidate == null) {
                candidate = trimToNull(environment.getProperty("DB_SCHEMA"));
            }
        }
        if (candidate == null && jdbcUrl != null) {
            int queryIdx = jdbcUrl.indexOf('?');
            if (queryIdx >= 0) {
                for (String param : jdbcUrl.substring(queryIdx + 1).split("&")) {
                    if (param.startsWith("currentSchema=")) {
                        candidate = trimToNull(param.substring("currentSchema=".length()));
                        break;
                    }
                }
            }
        }
        return DatabaseUrlEnvironmentPostProcessor.validateSchema(candidate);
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logActiveDataSource() throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            log.info("Active Database: {} {} | URL: {}",
                    meta.getDatabaseProductName(),
                    meta.getDatabaseProductVersion(),
                    meta.getURL());
        }
    }
}
