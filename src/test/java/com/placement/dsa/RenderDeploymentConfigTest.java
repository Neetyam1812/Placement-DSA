package com.placement.dsa;

import com.placement.dsa.config.DataSourceConfig;
import com.placement.dsa.config.DatabaseUrlEnvironmentPostProcessor;
import com.placement.dsa.config.DatabaseUrlEnvironmentPostProcessor.ParsedDatabaseConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RenderDeploymentConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("/actuator/health is publicly permitted and reports UP without authentication")
    void actuatorHealthIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("DatabaseUrlEnvironmentPostProcessor converts Neon/Render DATABASE_URL to JDBC and preserves query params")
    void convertsPostgresUriToJdbcAndAppendsSchema() {
        ParsedDatabaseConfig neon = DatabaseUrlEnvironmentPostProcessor.parseDatabaseUrl(
                "postgresql://neondb_owner:pass%40123@ep-cool-leaf.us-east-2.aws.neon.tech/neondb?sslmode=require",
                "placement_dsa");
        assertThat(neon.jdbcUrl())
                .isEqualTo("jdbc:postgresql://ep-cool-leaf.us-east-2.aws.neon.tech/neondb?sslmode=require&currentSchema=placement_dsa");
        assertThat(neon.username()).isEqualTo("neondb_owner");
        assertThat(neon.password()).isEqualTo("pass@123");

        ParsedDatabaseConfig renderUri = DatabaseUrlEnvironmentPostProcessor.parseDatabaseUrl(
                "postgres://render_usr:secret@dpg-abc-a.oregon-postgres.render.com:5432/placementdb",
                "custom_schema");
        assertThat(renderUri.jdbcUrl())
                .isEqualTo("jdbc:postgresql://dpg-abc-a.oregon-postgres.render.com:5432/placementdb?currentSchema=custom_schema");
        assertThat(renderUri.username()).isEqualTo("render_usr");
        assertThat(renderUri.password()).isEqualTo("secret");
    }

    @Test
    @DisplayName("DatabaseUrlEnvironmentPostProcessor populates render environment when DB_URL is omitted")
    void postProcessEnvironmentPopulatesRenderDatabaseProperties() {
        MockEnvironment env = new MockEnvironment()
                .withProperty("DATABASE_URL", "postgresql://u1:p1@db.example.com/appdb?sslmode=require")
                .withProperty("DB_SCHEMA", "placement_dsa");
        env.setActiveProfiles("render");

        DatabaseUrlEnvironmentPostProcessor processor = new DatabaseUrlEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, new SpringApplication(DsaApplication.class));

        assertThat(env.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://db.example.com/appdb?sslmode=require&currentSchema=placement_dsa");
        assertThat(env.getProperty("spring.datasource.username")).isEqualTo("u1");
        assertThat(env.getProperty("spring.datasource.password")).isEqualTo("p1");
    }

    @Test
    @DisplayName("DatabaseUrlEnvironmentPostProcessor appends currentSchema when explicit DB_URL omits it in render profile")
    void postProcessEnvironmentAppendsSchemaToExplicitDbUrl() {
        MockEnvironment env = new MockEnvironment()
                .withProperty("DB_URL", "jdbc:postgresql://ep-xyz.aws.neon.tech/neondb?sslmode=require")
                .withProperty("DB_SCHEMA", "custom_dsa");
        env.setActiveProfiles("render");

        DatabaseUrlEnvironmentPostProcessor processor = new DatabaseUrlEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, new SpringApplication(DsaApplication.class));

        assertThat(env.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://ep-xyz.aws.neon.tech/neondb?sslmode=require&currentSchema=custom_dsa");
    }

    @Test
    @DisplayName("DatabaseUrlEnvironmentPostProcessor fails loudly on invalid URL scheme or schema name")
    void rejectsInvalidDatabaseUrlOrSchemaName() {
        assertThatThrownBy(() -> DatabaseUrlEnvironmentPostProcessor.parseDatabaseUrl("mysql://host/db", "placement_dsa"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported DATABASE_URL scheme");

        assertThatThrownBy(() -> DatabaseUrlEnvironmentPostProcessor.parseDatabaseUrl(
                "postgresql://u:p@host/db", "bad; DROP TABLE users;--"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid PostgreSQL schema name");
    }

    @Test
    @DisplayName("Schema initializer creates missing PostgreSQL schema before Hibernate and skips H2")
    void schemaInitializerCreatesPostgresSchemaAndSkipsH2() throws Exception {
        // 1. Skips H2
        DataSource h2Ds = mock(DataSource.class);
        Connection h2Conn = mock(Connection.class);
        DatabaseMetaData h2Meta = mock(DatabaseMetaData.class);
        when(h2Ds.getConnection()).thenReturn(h2Conn);
        when(h2Conn.getMetaData()).thenReturn(h2Meta);
        when(h2Meta.getDatabaseProductName()).thenReturn("H2");
        when(h2Meta.getURL()).thenReturn("jdbc:h2:mem:testdb");

        DataSourceConfig.initializePostgreSqlSchema(h2Ds, new MockEnvironment());
        verify(h2Conn, never()).createStatement();

        // 2. Creates missing PostgreSQL schema
        DataSource pgDs = mock(DataSource.class);
        Connection pgConn = mock(Connection.class);
        DatabaseMetaData pgMeta = mock(DatabaseMetaData.class);
        PreparedStatement checkStmt = mock(PreparedStatement.class);
        ResultSet emptyRs = mock(ResultSet.class);
        Statement ddlStmt = mock(Statement.class);

        when(pgDs.getConnection()).thenReturn(pgConn);
        when(pgConn.getMetaData()).thenReturn(pgMeta);
        when(pgMeta.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(pgMeta.getURL()).thenReturn("jdbc:postgresql://ep.neon.tech/neondb?sslmode=require");
        when(pgConn.prepareStatement("SELECT 1 FROM information_schema.schemata WHERE schema_name = ?"))
                .thenReturn(checkStmt);
        when(checkStmt.executeQuery()).thenReturn(emptyRs);
        when(emptyRs.next()).thenReturn(false);
        when(pgConn.createStatement()).thenReturn(ddlStmt);
        when(pgConn.getAutoCommit()).thenReturn(true);

        MockEnvironment env = new MockEnvironment().withProperty("DB_SCHEMA", "placement_dsa");
        DataSourceConfig.initializePostgreSqlSchema(pgDs, env);

        verify(checkStmt).setString(1, "placement_dsa");
        verify(ddlStmt).execute("CREATE SCHEMA IF NOT EXISTS \"placement_dsa\"");

        // 3. Re-throws real DB connection exceptions cleanly
        DataSource failingDs = mock(DataSource.class);
        when(failingDs.getConnection()).thenThrow(new SQLException("Connection refused"));
        assertThatThrownBy(() -> DataSourceConfig.initializePostgreSqlSchema(failingDs, env))
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("Connection refused");

        // 4. Skips CREATE SCHEMA when schema already exists
        Connection existingConn = mock(Connection.class);
        DatabaseMetaData existingMeta = mock(DatabaseMetaData.class);
        PreparedStatement existingStmt = mock(PreparedStatement.class);
        ResultSet nonEmptyRs = mock(ResultSet.class);
        DataSource existingDs = mock(DataSource.class);

        when(existingDs.getConnection()).thenReturn(existingConn);
        when(existingConn.getMetaData()).thenReturn(existingMeta);
        when(existingMeta.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(existingMeta.getURL()).thenReturn("jdbc:postgresql://localhost:5432/Placement");
        when(existingConn.prepareStatement(anyString())).thenReturn(existingStmt);
        when(existingStmt.executeQuery()).thenReturn(nonEmptyRs);
        when(nonEmptyRs.next()).thenReturn(true);

        DataSourceConfig.initializePostgreSqlSchema(existingDs, env);
        verify(existingConn, never()).createStatement();
    }

    @Test
    @DisplayName("DatabaseUrlEnvironmentPostProcessor loads .env fallback safely without overriding explicit env or H2 tests")
    void readsDotEnvDatabaseEntriesSafely(@TempDir Path tempDir) throws Exception {
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, """
                # comment line
                GMAIL_USERNAME=test@gmail.com
                export DB_URL="jdbc:postgresql://ep-pooler.us-east-2.aws.neon.tech/neondb?sslmode=require"
                DB_USERNAME='neondb_owner'
                DB_PASSWORD=secret_pass
                DB_SCHEMA=placement_dsa
                """, StandardCharsets.UTF_8);

        DatabaseUrlEnvironmentPostProcessor processor = new DatabaseUrlEnvironmentPostProcessor() {
            @Override
            protected File resolveDotEnvFile() {
                return envFile.toFile();
            }
        };

        MockEnvironment localEnv = new MockEnvironment()
                .withProperty("DB_PASSWORD", "1812"); // Dangling local password without DB_URL must not mix with .env Neon host
        processor.postProcessEnvironment(localEnv, new SpringApplication(DsaApplication.class));
        assertThat(localEnv.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://ep-pooler.us-east-2.aws.neon.tech/neondb?sslmode=require&currentSchema=placement_dsa");
        assertThat(localEnv.getProperty("spring.datasource.username")).isEqualTo("neondb_owner");
        assertThat(localEnv.getProperty("spring.datasource.password")).isEqualTo("secret_pass");
        assertThat(localEnv.getProperty("app.db.schema")).isEqualTo("placement_dsa");

        MockEnvironment disabledEnv = new MockEnvironment()
                .withProperty("app.db.allow-dotenv", "false");
        processor.postProcessEnvironment(disabledEnv, new SpringApplication(DsaApplication.class));
        assertThat(disabledEnv.getProperty("spring.datasource.url")).isNull();

        MockEnvironment h2Env = new MockEnvironment()
                .withProperty("spring.datasource.url", "jdbc:h2:mem:testdb");
        processor.postProcessEnvironment(h2Env, new SpringApplication(DsaApplication.class));
        assertThat(h2Env.getProperty("spring.datasource.url")).isEqualTo("jdbc:h2:mem:testdb");
    }

    @Test
    @DisplayName("Render deployment config files, Dockerfile, .dockerignore, .gitignore, and render.yaml contain required settings")
    void verifyRenderDeploymentFiles() throws Exception {
        String mainProps = Files.readString(Path.of("src/main/resources/application.properties"), StandardCharsets.UTF_8);
        assertThat(mainProps).contains("server.port=${PORT:8081}");

        String renderProps = Files.readString(Path.of("src/main/resources/application-render.properties"), StandardCharsets.UTF_8);
        assertThat(renderProps).contains("app.db.schema=${DB_SCHEMA:placement_dsa}");
        assertThat(renderProps).contains("spring.datasource.url=${DB_URL:}");
        assertThat(renderProps).contains("spring.datasource.username=${DB_USERNAME:}");
        assertThat(renderProps).contains("spring.datasource.password=${DB_PASSWORD:}");
        assertThat(renderProps).contains("spring.jpa.properties.hibernate.default_schema=${DB_SCHEMA:placement_dsa}");
        assertThat(renderProps).contains("server.forward-headers-strategy=framework");
        assertThat(renderProps).contains("spring.thymeleaf.cache=true");
        assertThat(renderProps).contains("spring.devtools.restart.enabled=false");
        assertThat(renderProps).contains("spring.devtools.livereload.enabled=false");
        assertThat(renderProps).contains("spring.datasource.hikari.maximum-pool-size=5");
        assertThat(renderProps).contains("spring.datasource.hikari.minimum-idle=1");
        assertThat(renderProps).contains("spring.datasource.hikari.connection-timeout=20000");
        assertThat(renderProps).contains("spring.datasource.hikari.max-lifetime=600000");
        assertThat(renderProps).contains("management.endpoints.web.exposure.include=health");
        assertThat(renderProps).contains("management.health.mail.enabled=false");

        String dockerfile = Files.readString(Path.of("Dockerfile"), StandardCharsets.UTF_8);
        assertThat(dockerfile).contains("FROM maven:3.9.9-eclipse-temurin-17 AS builder");
        assertThat(dockerfile).contains("FROM eclipse-temurin:17-jre-alpine");
        assertThat(dockerfile).contains("-XX:+UseContainerSupport");
        assertThat(dockerfile).contains("-XX:MaxRAMPercentage=70.0");
        assertThat(dockerfile).contains("-XX:+UseSerialGC");
        assertThat(dockerfile).contains("${PORT:-8081}");

        String dockerignore = Files.readString(Path.of(".dockerignore"), StandardCharsets.UTF_8);
        assertThat(dockerignore).contains(".env").contains(".env.*").contains("target/")
                .contains("maven/").contains("*.zip").contains("data/")
                .contains("docs/").contains(".git/").contains(".vscode/").contains(".settings/");

        String gitignore = Files.readString(Path.of(".gitignore"), StandardCharsets.UTF_8);
        assertThat(gitignore).contains(".env").contains("maven/").contains("*.zip").contains("data/");

        String renderYaml = Files.readString(Path.of("render.yaml"), StandardCharsets.UTF_8);
        assertThat(renderYaml).contains("runtime: docker").contains("plan: free")
                .contains("healthCheckPath: /actuator/health")
                .contains("SPRING_PROFILES_ACTIVE").contains("render")
                .contains("DB_URL").contains("DB_USERNAME").contains("DB_PASSWORD")
                .contains("DB_SCHEMA").contains("placement_dsa")
                .contains("AI_PROVIDER").contains("fallback");
    }
}
