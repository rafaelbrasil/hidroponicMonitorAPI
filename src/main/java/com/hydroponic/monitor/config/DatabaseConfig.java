package com.hydroponic.monitor.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.net.URI;

/**
 * DATABASE CONFIGURATION
 * ─────────────────────────────────────────────────────────────────
 * dev  (default):  H2 in-memory, configured from application.properties
 * prod (Render):   PostgreSQL via DATABASE_URL env var.
 *
 * Render injects DATABASE_URL as   postgresql://user:pass@host/db
 * JDBC requires                    jdbc:postgresql://user:pass@host/db
 * This class normalises the URL automatically.
 */
@Configuration
public class DatabaseConfig {

    // ── Dev / H2 ─────────────────────────────────────────────────────────
    @Bean
    @Profile("!prod")
    public DataSource h2DataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.driver-class-name}") String driver,
            @Value("${spring.datasource.username:sa}") String username,
            @Value("${spring.datasource.password:}") String password) {

        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName(driver);
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        return ds;
    }

    // ── Production / PostgreSQL (Render.com) ─────────────────────────────
    @Bean
    @Profile("prod")
    public DataSource prodDataSource(
            @Value("${DATABASE_URL}") String databaseUrl) {

        // Render DATABASE_URL format: postgresql://user:pass@host:port/dbname
        // The PostgreSQL JDBC driver does NOT accept user:pass@ embedded in URL.
        // We must parse the URI and pass credentials separately to HikariCP.
        try {
            // Swap scheme so java.net.URI can parse it (postgresql:// isn't standard)
            URI uri = new URI(databaseUrl
                    .replace("postgresql://", "http://")
                    .replace("postgres://",   "http://"));

            String host     = uri.getHost();
            int    port     = uri.getPort() == -1 ? 5432 : uri.getPort();
            String database = uri.getPath().substring(1); // strip leading "/"
            String userInfo = uri.getUserInfo();           // "user:password"
            String username = userInfo.split(":", 2)[0];
            String password = userInfo.split(":", 2)[1];

            String jdbcUrl  = String.format("jdbc:postgresql://%s:%d/%s", host, port, database);

            HikariConfig cfg = new HikariConfig();
            cfg.setDriverClassName("org.postgresql.Driver");
            cfg.setJdbcUrl(jdbcUrl);
            cfg.setUsername(username);
            cfg.setPassword(password);
            cfg.setMaximumPoolSize(3);   // Render free PostgreSQL: connection limit
            cfg.setMinimumIdle(1);
            cfg.setConnectionTimeout(20_000);
            cfg.setIdleTimeout(300_000);

            return new HikariDataSource(cfg);

        } catch (Exception e) {
            throw new RuntimeException(
                "Failed to parse DATABASE_URL — expected postgresql://user:pass@host:port/db", e);
        }
    }
}
