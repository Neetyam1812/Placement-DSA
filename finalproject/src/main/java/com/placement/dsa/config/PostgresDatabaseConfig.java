package com.placement.dsa.config;

import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Configures the PostgreSQL DataSource when the 'postgres' profile is active
 * and ensures the dedicated target schema exists before Hibernate auto-creates tables.
 */
@Configuration
@Profile("postgres")
@EnableConfigurationProperties(PostgresDataSourceProperties.class)
public class PostgresDatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(PostgresDatabaseConfig.class);

    private final PostgresDataSourceProperties properties;

    public PostgresDatabaseConfig(PostgresDataSourceProperties properties) {
        this.properties = properties;
    }

    @Bean
    @Primary
    public DataSource dataSource() throws SQLException {
        HikariDataSource dataSource = DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .driverClassName(properties.getDriverClassName())
                .url(properties.getUrl())
                .username(properties.getUsername())
                .password(properties.getPassword())
                .build();

        ensureSchemaExists(dataSource, properties.getSchema());
        return dataSource;
    }

    private void ensureSchemaExists(DataSource dataSource, String schema) throws SQLException {
        if (schema == null || schema.isBlank()) {
            return;
        }
        String trimmed = schema.trim();
        if (!trimmed.matches("^[a-zA-Z_][a-zA-Z0-9_]*$")) {
            throw new IllegalArgumentException("Invalid PostgreSQL schema name: " + trimmed);
        }
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA IF NOT EXISTS \"" + trimmed + "\"");
            log.info("Verified PostgreSQL schema '{}' is ready for automatic table creation (ddl-auto={}).",
                    trimmed, properties.getDdlAuto());
        }
    }
}
