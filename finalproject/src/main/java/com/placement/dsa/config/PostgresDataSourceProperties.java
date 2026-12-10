package com.placement.dsa.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Explicit PostgreSQL configuration properties with standard getters and setters
 * used to connect to the pgAdmin 4 / PostgreSQL database and initialize schema/tables.
 */
@ConfigurationProperties(prefix = "app.postgres.datasource")
public class PostgresDataSourceProperties {

    private String url;
    private String username;
    private String password;
    private String driverClassName = "org.postgresql.Driver";
    private String schema = "placement_dsa";
    private String ddlAuto = "update";

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDriverClassName() {
        return driverClassName;
    }

    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }

    public String getSchema() {
        return schema;
    }

    public void setSchema(String schema) {
        this.schema = schema;
    }

    public String getDdlAuto() {
        return ddlAuto;
    }

    public void setDdlAuto(String ddlAuto) {
        this.ddlAuto = ddlAuto;
    }
}
