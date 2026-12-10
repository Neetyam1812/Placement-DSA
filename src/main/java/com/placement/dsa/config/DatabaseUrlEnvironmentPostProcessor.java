package com.placement.dsa.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.Profiles;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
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
        // Preserve non-PostgreSQL datasources such as H2 in tests or MySQL profiles
        String currentDatasourceUrl = trimToNull(environment.getProperty("spring.datasource.url"));
        if (currentDatasourceUrl != null
                && (currentDatasourceUrl.startsWith("jdbc:h2:") || currentDatasourceUrl.startsWith("jdbc:mysql:"))) {
            return;
        }
        if (environment.acceptsProfiles(Profiles.of("mysql", "prod"))) {
            return;
        }

        boolean isRenderProfile = environment.acceptsProfiles(Profiles.of("render"));
        String explicitSpringUrl = trimToNull(environment.getProperty("SPRING_DATASOURCE_URL"));
        String dbUrl = trimToNull(environment.getProperty("DB_URL"));
        String databaseUrl = trimToNull(environment.getProperty("DATABASE_URL"));

        Map<String, String> dotEnv = Map.of();
        if (explicitSpringUrl == null && dbUrl == null && databaseUrl == null
                && !Boolean.FALSE.equals(environment.getProperty("app.db.allow-dotenv", Boolean.class))) {
            dotEnv = readDotEnvEntries(resolveDotEnvFile());
        }

        if (!isRenderProfile && databaseUrl == null && dotEnv.isEmpty()) {
            return;
        }

        String dotEnvSchema = trimToNull(dotEnv.get("DB_SCHEMA"));
        String schema = validateSchema(
                trimToNull(environment.getProperty("DB_SCHEMA")) != null
                        ? environment.getProperty("DB_SCHEMA")
                        : (dotEnvSchema != null ? dotEnvSchema : resolveSchema(environment)));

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
            applyParsedUrlOverrides(environment, parseDatabaseUrl(databaseUrl, schema), overrides);
        } else if (!dotEnv.isEmpty()) {
            applyDotEnvOverrides(environment, dotEnv, schema, overrides);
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

    private static void applyParsedUrlOverrides(
            ConfigurableEnvironment environment,
            ParsedDatabaseConfig parsed,
            Map<String, Object> overrides) {
        overrides.put("spring.datasource.url", parsed.jdbcUrl());

        if (parsed.username() != null && trimToNull(environment.getProperty("SPRING_DATASOURCE_USERNAME")) == null) {
            overrides.put("spring.datasource.username", parsed.username());
        }
        if (parsed.password() != null && trimToNull(environment.getProperty("SPRING_DATASOURCE_PASSWORD")) == null) {
            overrides.put("spring.datasource.password", parsed.password());
        }
    }

    static void applyDotEnvOverrides(
            ConfigurableEnvironment environment,
            Map<String, String> dotEnv,
            String schema,
            Map<String, Object> overrides) {
        String dotEnvDbUrl = trimToNull(dotEnv.get("DB_URL"));
        String dotEnvDatabaseUrl = trimToNull(dotEnv.get("DATABASE_URL"));
        String dotEnvUser = trimToNull(dotEnv.get("DB_USERNAME"));
        String dotEnvPass = trimToNull(dotEnv.get("DB_PASSWORD"));
        String dotEnvSchema = trimToNull(dotEnv.get("DB_SCHEMA"));

        if (dotEnvDbUrl != null) {
            overrides.put("spring.datasource.url", appendCurrentSchemaIfMissing(dotEnvDbUrl, schema));
        } else if (dotEnvDatabaseUrl != null) {
            applyParsedUrlOverrides(environment, parseDatabaseUrl(dotEnvDatabaseUrl, schema), overrides);
        } else {
            return;
        }

        if (dotEnvUser != null && trimToNull(environment.getProperty("SPRING_DATASOURCE_USERNAME")) == null) {
            overrides.put("spring.datasource.username", dotEnvUser);
        }
        if (dotEnvPass != null && trimToNull(environment.getProperty("SPRING_DATASOURCE_PASSWORD")) == null) {
            overrides.put("spring.datasource.password", dotEnvPass);
        }
        if (dotEnvSchema != null && trimToNull(environment.getProperty("DB_SCHEMA")) == null) {
            overrides.put("app.db.schema", schema);
            overrides.put("spring.jpa.properties.hibernate.default_schema", schema);
        }
    }

    protected File resolveDotEnvFile() {
        File envFile = new File(System.getProperty("user.dir"), ".env");
        return envFile.exists() ? envFile : new File(".env");
    }

    static Map<String, String> readDotEnvEntries(File envFile) {
        if (envFile == null || !envFile.exists() || !envFile.isFile()) {
            return Map.of();
        }
        Map<String, String> entries = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(envFile, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.replace("\uFEFF", "").trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("export ")) {
                    trimmed = trimmed.substring(7).trim();
                }
                int eqIdx = trimmed.indexOf('=');
                if (eqIdx <= 0) {
                    continue;
                }
                String k = trimmed.substring(0, eqIdx).trim();
                String v = trimmed.substring(eqIdx + 1).trim();
                if (v.length() >= 2 && ((v.startsWith("\"") && v.endsWith("\""))
                        || (v.startsWith("'") && v.endsWith("'")))) {
                    v = v.substring(1, v.length() - 1);
                }
                entries.put(k, v);
            }
        } catch (Exception ignored) {
            return Map.of();
        }
        return entries;
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public record ParsedDatabaseConfig(String jdbcUrl, String username, String password) {
    }
}
