package com.placement.dsa.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.Profiles;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Normalizes PostgreSQL connection configuration for cloud deployments (Render / Neon):
 * - Converts libpq-style DATABASE_URL (postgresql://user:pass@host:port/db) into JDBC properties
 *   when DB_URL and SPRING_DATASOURCE_URL are not explicitly provided.
 * - Ensures PostgreSQL JDBC URLs include currentSchema matching DB_SCHEMA (default placement_dsa)
 *   in the render profile without hiding invalid URL formats or real connection errors.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    static final String PROPERTY_SOURCE_NAME = "renderDatabaseProperties";
    private static final String DEFAULT_SCHEMA = "placement_dsa";
    private static final Pattern SCHEMA_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");

    @Override
    public int getOrder() {
        // Run after ConfigDataEnvironmentPostProcessor loads application*.properties
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        boolean isRenderProfile = environment.acceptsProfiles(Profiles.of("render"));
        String explicitSpringUrl = trimToNull(environment.getProperty("SPRING_DATASOURCE_URL"));
        String dbUrl = trimToNull(environment.getProperty("DB_URL"));
        String databaseUrl = trimToNull(environment.getProperty("DATABASE_URL"));

        if (!isRenderProfile && databaseUrl == null) {
            return;
        }

        // Preserve non-PostgreSQL datasources such as H2 in automated tests
        String currentDatasourceUrl = trimToNull(environment.getProperty("spring.datasource.url"));
        if (currentDatasourceUrl != null && currentDatasourceUrl.startsWith("jdbc:h2:")) {
            return;
        }

        String schema = validateSchema(resolveSchema(environment));
        Map<String, Object> overrides = new LinkedHashMap<>();

        if (explicitSpringUrl != null) {
            if (isRenderProfile && explicitSpringUrl.startsWith("jdbc:postgresql://")) {
                String withSchema = appendCurrentSchemaIfMissing(explicitSpringUrl, schema);
                if (!withSchema.equals(explicitSpringUrl)) {
                    overrides.put("spring.datasource.url", withSchema);
                }
            }
        } else if (dbUrl != null) {
            if (isRenderProfile && dbUrl.startsWith("jdbc:postgresql://")) {
                String withSchema = appendCurrentSchemaIfMissing(dbUrl, schema);
                if (!withSchema.equals(dbUrl)) {
                    overrides.put("spring.datasource.url", withSchema);
                }
            }
        } else if (databaseUrl != null) {
            ParsedDatabaseConfig parsed = parseDatabaseUrl(databaseUrl, schema);
            overrides.put("spring.datasource.url", parsed.jdbcUrl());

            if (parsed.username() != null && trimToNull(environment.getProperty("DB_USERNAME")) == null
                    && trimToNull(environment.getProperty("SPRING_DATASOURCE_USERNAME")) == null) {
                overrides.put("spring.datasource.username", parsed.username());
            }
            if (parsed.password() != null && trimToNull(environment.getProperty("DB_PASSWORD")) == null
                    && trimToNull(environment.getProperty("SPRING_DATASOURCE_PASSWORD")) == null) {
                overrides.put("spring.datasource.password", parsed.password());
            }
        }

        if (!overrides.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, overrides));
        }
    }

    /**
     * Parses either a jdbc:postgresql:// URL or a postgresql:// / postgres:// URI into JDBC fields.
     */
    public static ParsedDatabaseConfig parseDatabaseUrl(String rawUrl, String schema) {
        String trimmed = trimToNull(rawUrl);
        if (trimmed == null) {
            throw new IllegalArgumentException("DATABASE_URL must not be blank.");
        }
        String validatedSchema = validateSchema(schema != null ? schema : DEFAULT_SCHEMA);

        if (trimmed.startsWith("jdbc:postgresql://")) {
            return new ParsedDatabaseConfig(appendCurrentSchemaIfMissing(trimmed, validatedSchema), null, null);
        }

        String normalizedScheme;
        if (trimmed.startsWith("postgres://")) {
            normalizedScheme = "postgresql://" + trimmed.substring("postgres://".length());
        } else if (trimmed.startsWith("postgresql://")) {
            normalizedScheme = trimmed;
        } else {
            throw new IllegalArgumentException(
                    "Unsupported DATABASE_URL scheme. Expected postgresql://, postgres://, or jdbc:postgresql://.");
        }

        URI uri = URI.create(normalizedScheme);
        String host = trimToNull(uri.getHost());
        if (host == null) {
            throw new IllegalArgumentException("DATABASE_URL is missing a PostgreSQL hostname.");
        }
        String path = uri.getPath();
        String dbName = (path != null && path.startsWith("/")) ? path.substring(1) : path;
        if (dbName == null || dbName.isBlank()) {
            throw new IllegalArgumentException("DATABASE_URL is missing a PostgreSQL database name.");
        }

        StringBuilder jdbc = new StringBuilder("jdbc:postgresql://").append(host);
        if (uri.getPort() > 0) {
            jdbc.append(':').append(uri.getPort());
        }
        jdbc.append('/').append(dbName);

        String rawQuery = trimToNull(uri.getRawQuery());
        if (rawQuery != null) {
            jdbc.append('?').append(rawQuery);
        }

        String username = null;
        String password = null;
        String rawUserInfo = uri.getRawUserInfo();
        if (rawUserInfo != null && !rawUserInfo.isEmpty()) {
            int colonIdx = rawUserInfo.indexOf(':');
            if (colonIdx >= 0) {
                username = URLDecoder.decode(rawUserInfo.substring(0, colonIdx), StandardCharsets.UTF_8);
                password = URLDecoder.decode(rawUserInfo.substring(colonIdx + 1), StandardCharsets.UTF_8);
            } else {
                username = URLDecoder.decode(rawUserInfo, StandardCharsets.UTF_8);
            }
        }

        return new ParsedDatabaseConfig(appendCurrentSchemaIfMissing(jdbc.toString(), validatedSchema), username, password);
    }

    static String appendCurrentSchemaIfMissing(String jdbcUrl, String schema) {
        if (jdbcUrl == null || !jdbcUrl.startsWith("jdbc:postgresql://")) {
            return jdbcUrl;
        }
        if (jdbcUrl.contains("currentSchema=")) {
            return jdbcUrl;
        }
        String separator = jdbcUrl.contains("?") ? "&" : "?";
        return jdbcUrl + separator + "currentSchema=" + validateSchema(schema);
    }

    static String validateSchema(String schema) {
        String candidate = trimToNull(schema);
        if (candidate == null) {
            return DEFAULT_SCHEMA;
        }
        if (!SCHEMA_PATTERN.matcher(candidate).matches()) {
            throw new IllegalArgumentException(
                    "Invalid PostgreSQL schema name '" + candidate + "'. Only letters, digits, and underscores are allowed.");
        }
        return candidate;
    }

    private static String resolveSchema(ConfigurableEnvironment environment) {
        String schema = trimToNull(environment.getProperty("DB_SCHEMA"));
        if (schema != null) return schema;
        schema = trimToNull(environment.getProperty("app.db.schema"));
        if (schema != null) return schema;
        schema = trimToNull(environment.getProperty("spring.jpa.properties.hibernate.default_schema"));
        return schema != null ? schema : DEFAULT_SCHEMA;
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public record ParsedDatabaseConfig(String jdbcUrl, String username, String password) {
    }
}
